package com.licenseiq.domain.request;

import com.licenseiq.common.*;
import com.licenseiq.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// ── Entity ───────────────────────────────────────────────────────────────────

// ── Repository ───────────────────────────────────────────────────────────────

// ── DTOs ─────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final AccessRequestService requestService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RequestDTO.Response>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(requestService.findAll()));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<RequestDTO.Response>>> getMine(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(requestService.findMyRequests(principal.getId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RequestDTO.Response>> create(
            @Valid @RequestBody RequestDTO.CreateRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Request submitted", requestService.create(req, principal.getId())));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RequestDTO.Response>> approve(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Request approved", requestService.approve(id, principal.getId())));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RequestDTO.Response>> reject(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Request rejected", requestService.reject(id, principal.getId())));
    }
}
