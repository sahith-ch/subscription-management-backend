package com.licenseiq.domain.license;

import com.licenseiq.common.ApiResponse;
import com.licenseiq.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// ── DTOs ─────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LicenseDTO.Response>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(licenseService.findAll()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<LicenseDTO.Response>>> getByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(licenseService.findByUser(userId)));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LicenseDTO.Response>> assign(
            @Valid @RequestBody LicenseDTO.AssignRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("License assigned", licenseService.assign(req, principal.getId())));
    }

    @DeleteMapping("/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> revoke(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        licenseService.revoke(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok("License revoked", null));
    }

    @PutMapping("/{userId}/{toolId}/ping")
    public ResponseEntity<Void> ping(@PathVariable UUID userId, @PathVariable UUID toolId) {
        licenseService.updateLastActive(userId, toolId);
        return ResponseEntity.ok().build();
    }
}
