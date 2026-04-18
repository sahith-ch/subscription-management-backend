package com.licenseiq.domain.analytics;

import com.licenseiq.common.ApiResponse;
import com.licenseiq.domain.license.LicenseRepository;
import com.licenseiq.domain.tool.*;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

// ── DTOs ─────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

// ── Controller ───────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AnalyticsDTO.Summary>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getSummary()));
    }

    @GetMapping("/by-tool")
    public ResponseEntity<ApiResponse<List<AnalyticsDTO.ToolBreakdown>>> getByTool() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getByTool()));
    }

    @GetMapping("/inactive")
    public ResponseEntity<ApiResponse<List<AnalyticsDTO.InactiveUser>>> getInactive(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getInactiveUsers(days)));
    }

    @GetMapping("/optimization")
    public ResponseEntity<ApiResponse<List<AnalyticsDTO.OptimizationTip>>> getOptimization() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getOptimizationTips()));
    }
}
