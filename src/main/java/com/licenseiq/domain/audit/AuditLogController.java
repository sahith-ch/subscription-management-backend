package com.licenseiq.domain.audit;

import com.licenseiq.common.ApiResponse;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// ── Entity ───────────────────────────────────────────────────────────────────

// ── Repository ───────────────────────────────────────────────────────────────

// ── DTO ──────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<AuditLogDTO.PageResponse>> getAll(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.ok(auditLogService.findAll(page, size)));
    }

    @GetMapping("/actor/{actorId}")
    public ResponseEntity<ApiResponse<List<AuditLogDTO.Response>>> getByActor(@PathVariable UUID actorId) {
        return ResponseEntity.ok(ApiResponse.ok(auditLogService.findByActor(actorId)));
    }
}
