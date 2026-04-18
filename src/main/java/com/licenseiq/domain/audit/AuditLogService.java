package com.licenseiq.domain.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    AuditLogDTO.PageResponse findAll(int page, int size) {
        Page<AuditLog> result = auditLogRepository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(page, size));
        return AuditLogDTO.PageResponse.builder()
                .logs(result.getContent().stream().map(AuditLogDTO.Response::from).collect(Collectors.toList()))
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    List<AuditLogDTO.Response> findByActor(UUID actorId) {
        return auditLogRepository.findByActorIdOrderByCreatedAtDesc(actorId).stream()
                .map(AuditLogDTO.Response::from).collect(Collectors.toList());
    }
}
