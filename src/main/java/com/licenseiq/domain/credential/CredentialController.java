package com.licenseiq.domain.credential;

import com.licenseiq.common.*;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// ── Entity ───────────────────────────────────────────────────────────────────

// ── Repository ───────────────────────────────────────────────────────────────

// ── DTOs ─────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/credentials")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CredentialController {

    private final CredentialService credentialService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CredentialDTO.Response>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(credentialService.findAll()));
    }

    @GetMapping("/{id}/reveal")
    public ResponseEntity<ApiResponse<CredentialDTO.RevealResponse>> reveal(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(credentialService.reveal(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CredentialDTO.Response>> create(
            @Valid @RequestBody CredentialDTO.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Credential stored", credentialService.create(req)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        credentialService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Credential deleted", null));
    }
}
