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

class AnalyticsDTO {

    @Data
    @Builder
    static class Summary {
        private BigDecimal totalMonthlySpend;
        private BigDecimal totalAnnualSpend;
        private BigDecimal wastedMonthlySpend;
        private int        totalLicenses;
        private int        assignedLicenses;
        private int        availableLicenses;
        private int        utilizationPct;
        private int        inactiveUsers;
        private int        toolCount;
    }

    @Data @Builder
    static class ToolBreakdown {
        private UUID toolId;
        private String     toolName;
        private String     toolAbbr;
        private int        totalSeats;
        private int        assignedSeats;
        private int        utilizationPct;
        private BigDecimal costMonthly;
        private BigDecimal wastedCost;
        private String     renewalDate;
        private String     status;
    }

    @Data @Builder
    static class InactiveUser {
        private UUID   userId;
        private String userName;
        private String userEmail;
        private UUID   toolId;
        private String toolName;
        private Instant lastActiveAt;
        private long   daysInactive;
    }

    @Data @Builder
    static class OptimizationTip {
        private UUID       toolId;
        private String     toolName;
        private String     suggestion;
        private BigDecimal potentialSaving;
        private String     priority;
    }
}
