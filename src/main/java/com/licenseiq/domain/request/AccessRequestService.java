package com.licenseiq.domain.request;

import com.licenseiq.common.Audited;
import com.licenseiq.common.BusinessException;
import com.licenseiq.common.ResourceNotFoundException;
import com.licenseiq.domain.license.License;
import com.licenseiq.domain.license.LicenseRepository;
import com.licenseiq.domain.tool.Tool;
import com.licenseiq.domain.tool.ToolRepository;
import com.licenseiq.domain.user.User;
import com.licenseiq.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccessRequestService {

    private final AccessRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ToolRepository toolRepository;
    private final LicenseRepository licenseRepository;

    List<RequestDTO.Response> findAll() {
        return requestRepository.findAllWithDetails().stream()
                .map(RequestDTO.Response::from).collect(Collectors.toList());
    }

    List<RequestDTO.Response> findMyRequests(UUID userId) {
        return requestRepository.findByUserId(userId).stream()
                .map(RequestDTO.Response::from).collect(Collectors.toList());
    }

    @Transactional
    RequestDTO.Response create(RequestDTO.CreateRequest req, UUID requesterId) {
        User user = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", requesterId));
        Tool tool = toolRepository.findById(req.getToolId())
                .orElseThrow(() -> new ResourceNotFoundException("Tool", req.getToolId()));

        if (licenseRepository.existsByUserIdAndToolIdAndStatus(
                requesterId, req.getToolId(), License.LicenseStatus.ACTIVE)) {
            throw new BusinessException("You already have an active license for " + tool.getName());
        }

        AccessRequest request = AccessRequest.builder()
                .user(user).tool(tool)
                .reason(req.getReason())
                .status(AccessRequest.RequestStatus.PENDING)
                .build();
        return RequestDTO.Response.from(requestRepository.save(request));
    }

    @Transactional
    @Audited(action = "Request approved", type = "SUCCESS")
    RequestDTO.Response approve(UUID requestId, UUID adminId) {
        AccessRequest request = getOrThrow(requestId);
        assertPending(request);
        request.setStatus(AccessRequest.RequestStatus.APPROVED);
        request.setReviewedBy(adminId);
        request.setReviewedAt(Instant.now());

        // Auto-assign license
        Tool tool = request.getTool();
        int assigned = licenseRepository.countByToolIdAndStatus(tool.getId(), License.LicenseStatus.ACTIVE);
        if (assigned < tool.getTotalSeats()) {
            License license = License.builder()
                    .user(request.getUser()).tool(tool)
                    .status(License.LicenseStatus.ACTIVE)
                    .assignedBy(adminId)
                    .lastActiveAt(Instant.now())
                    .build();
            licenseRepository.save(license);
        }
        return RequestDTO.Response.from(requestRepository.save(request));
    }

    @Transactional
    @Audited(action = "Request rejected", type = "DANGER")
    RequestDTO.Response reject(UUID requestId, UUID adminId) {
        AccessRequest request = getOrThrow(requestId);
        assertPending(request);
        request.setStatus(AccessRequest.RequestStatus.REJECTED);
        request.setReviewedBy(adminId);
        request.setReviewedAt(Instant.now());
        return RequestDTO.Response.from(requestRepository.save(request));
    }

    private AccessRequest getOrThrow(UUID id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request", id));
    }

    private void assertPending(AccessRequest r) {
        if (r.getStatus() != AccessRequest.RequestStatus.PENDING) {
            throw new BusinessException("Request is already " + r.getStatus());
        }
    }
}
