package com.licenseiq.domain.tool;

import com.licenseiq.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

// ── DTO ──────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────


// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/tools")
@RequiredArgsConstructor
public class ToolController {

    private final ToolService toolService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ToolDTO.Response>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(toolService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ToolDTO.Response>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toolService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ToolDTO.Response>> create(@Valid @RequestBody ToolDTO.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tool created", toolService.create(req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ToolDTO.Response>> update(
            @PathVariable UUID id, @RequestBody ToolDTO.UpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Tool updated", toolService.update(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        toolService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Tool deleted", null));
    }
}
