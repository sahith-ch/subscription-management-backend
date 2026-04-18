package com.licenseiq.domain.license;

import com.licenseiq.common.Audited;
import com.licenseiq.common.BusinessException;
import com.licenseiq.common.ResourceNotFoundException;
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
class LicenseService {

    private final LicenseRepository licenseRepository;
    private final UserRepository userRepository;
    private final ToolRepository toolRepository;

    List<LicenseDTO.Response> findAll() {
        try {
            return licenseRepository.findAllActiveWithDetails().stream()
                    .map(LicenseDTO.Response::from)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    List<LicenseDTO.Response> findByUser(UUID userId) {
        return licenseRepository.findByUserId(userId).stream()
                .map(LicenseDTO.Response::from)
                .collect(Collectors.toList());
    }

    @Transactional
    @Audited(action = "License assigned", type = "SUCCESS")
    LicenseDTO.Response assign(LicenseDTO.AssignRequest req, UUID assignedBy) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", req.getUserId()));
        Tool tool = toolRepository.findById(req.getToolId())
                .orElseThrow(() -> new ResourceNotFoundException("Tool", req.getToolId()));

        if (licenseRepository.existsByUserIdAndToolIdAndStatus(
                req.getUserId(), req.getToolId(), License.LicenseStatus.ACTIVE)) {
            throw new BusinessException(user.getName() + " already has an active license for " + tool.getName());
        }

        int assigned = licenseRepository.countByToolIdAndStatus(tool.getId(), License.LicenseStatus.ACTIVE);
        if (assigned >= tool.getTotalSeats()) {
            throw new BusinessException("No seats available for " + tool.getName());
        }

        License license = License.builder()
                .user(user).tool(tool)
                .status(License.LicenseStatus.ACTIVE)
                .assignedBy(assignedBy)
                .lastActiveAt(Instant.now())
                .build();

        return LicenseDTO.Response.from(licenseRepository.save(license));
    }

    @Transactional
    @Audited(action = "License revoked", type = "DANGER")
    void revoke(UUID licenseId, UUID revokedBy) {
        License license = licenseRepository.findById(licenseId)
                .orElseThrow(() -> new ResourceNotFoundException("License", licenseId));
        if (license.getStatus() == License.LicenseStatus.REVOKED) {
            throw new BusinessException("License is already revoked");
        }
        license.setStatus(License.LicenseStatus.REVOKED);
        license.setRevokedAt(Instant.now());
        license.setRevokedBy(revokedBy);
        licenseRepository.save(license);
    }

    @Transactional
    void updateLastActive(UUID userId, UUID toolId) {
        licenseRepository.findByUserIdAndToolId(userId, toolId)
                .ifPresent(l -> {
                    l.setLastActiveAt(Instant.now());
                    licenseRepository.save(l);
                });
    }
}
