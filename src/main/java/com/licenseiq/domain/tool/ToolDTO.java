package com.licenseiq.domain.tool;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

class ToolDTO {

    @Data
    @Builder
    static class Response {
        private UUID id;
        private String name;
        private String abbr;
        private int totalSeats;
        private int assignedSeats;
        private BigDecimal costMonthly;
        private LocalDate renewalDate;
        private Tool.ToolStatus status;
        private String websiteUrl;
        private int utilizationPct;
        private BigDecimal wastedCost;

        static Response from(Tool t, int assigned) {
            int pct = t.getTotalSeats() == 0 ? 0 : (assigned * 100) / t.getTotalSeats();
            int unused = t.getTotalSeats() - assigned;
            BigDecimal wasted = t.getCostMonthly()
                    .multiply(BigDecimal.valueOf(unused))
                    .divide(BigDecimal.valueOf(Math.max(t.getTotalSeats(), 1)), 2, java.math.RoundingMode.HALF_UP);
            return Response.builder()
                    .id(t.getId()).name(t.getName()).abbr(t.getAbbr())
                    .totalSeats(t.getTotalSeats()).assignedSeats(assigned)
                    .costMonthly(t.getCostMonthly()).renewalDate(t.getRenewalDate())
                    .status(t.getStatus()).websiteUrl(t.getWebsiteUrl())
                    .utilizationPct(pct).wastedCost(wasted)
                    .build();
        }
    }

    @Data
    static class CreateRequest {
        @NotBlank
        private String name;
        @NotBlank
        @Size(max = 5)
        private String abbr;
        @Min(1)
        private int totalSeats;
        @NotNull
        private BigDecimal costMonthly;
        private LocalDate renewalDate;
        private String websiteUrl;
    }

    @Data
    static class UpdateRequest {
        private String name;
        private Integer totalSeats;
        private BigDecimal costMonthly;
        private LocalDate renewalDate;
        private String websiteUrl;
        private Tool.ToolStatus status;
    }
}
