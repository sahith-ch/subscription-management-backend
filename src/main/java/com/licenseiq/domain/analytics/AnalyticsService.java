package com.licenseiq.domain.analytics;


import com.licenseiq.domain.license.License;
import com.licenseiq.domain.license.LicenseRepository;
import com.licenseiq.domain.tool.Tool;
import com.licenseiq.domain.tool.ToolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AnalyticsService {

    private final ToolRepository toolRepository;
    private final LicenseRepository licenseRepository;

    AnalyticsDTO.Summary getSummary() {
        List<Tool> tools    = toolRepository.findAll();
        int totalSeats      = tools.stream().mapToInt(Tool::getTotalSeats).sum();
        int assignedSeats   = tools.stream().mapToInt(t -> licenseRepository.countByToolIdAndStatus(t.getId(), License.LicenseStatus.ACTIVE)).sum();

        BigDecimal monthly  = tools.stream()
                .map(Tool::getCostMonthly)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal wasted   = tools.stream().map(t -> {
            int assigned  = licenseRepository.countByToolIdAndStatus(t.getId(), License.LicenseStatus.ACTIVE);
            int unused    = t.getTotalSeats() - assigned;
            if (unused <= 0 || t.getTotalSeats() == 0) return BigDecimal.ZERO;
            return t.getCostMonthly()
                    .multiply(BigDecimal.valueOf(unused))
                    .divide(BigDecimal.valueOf(t.getTotalSeats()), 2, RoundingMode.HALF_UP);
        }).reduce(BigDecimal.ZERO, BigDecimal::add);

        Instant cutoff      = Instant.now().minus(30, ChronoUnit.DAYS);
        int     inactive    = licenseRepository.findInactiveSince(cutoff).size();
        int     util        = totalSeats == 0 ? 0 : (assignedSeats * 100) / totalSeats;

        return AnalyticsDTO.Summary.builder()
                .totalMonthlySpend(monthly)
                .totalAnnualSpend(monthly.multiply(BigDecimal.valueOf(12)))
                .wastedMonthlySpend(wasted)
                .totalLicenses(totalSeats)
                .assignedLicenses(assignedSeats)
                .availableLicenses(totalSeats - assignedSeats)
                .utilizationPct(util)
                .inactiveUsers(inactive)
                .toolCount(tools.size())
                .build();
    }

    List<AnalyticsDTO.ToolBreakdown> getByTool() {
        return toolRepository.findAll().stream().map(t -> {
                    int assigned  = licenseRepository.countByToolIdAndStatus(t.getId(), License.LicenseStatus.ACTIVE);
                    int unused    = t.getTotalSeats() - assigned;
                    int util      = t.getTotalSeats() == 0 ? 0 : (assigned * 100) / t.getTotalSeats();
                    BigDecimal wasted = unused <= 0 || t.getTotalSeats() == 0 ? BigDecimal.ZERO :
                            t.getCostMonthly()
                                    .multiply(BigDecimal.valueOf(unused))
                                    .divide(BigDecimal.valueOf(t.getTotalSeats()), 2, RoundingMode.HALF_UP);
                    return AnalyticsDTO.ToolBreakdown.builder()
                            .toolId(t.getId()).toolName(t.getName()).toolAbbr(t.getAbbr())
                            .totalSeats(t.getTotalSeats()).assignedSeats(assigned)
                            .utilizationPct(util).costMonthly(t.getCostMonthly())
                            .wastedCost(wasted)
                            .renewalDate(t.getRenewalDate() != null ? t.getRenewalDate().toString() : null)
                            .status(t.getStatus().name())
                            .build();
                }).sorted(Comparator.comparing(AnalyticsDTO.ToolBreakdown::getCostMonthly).reversed())
                .collect(Collectors.toList());
    }

    List<AnalyticsDTO.InactiveUser> getInactiveUsers(int days) {
        Instant cutoff = Instant.now().minus(days, ChronoUnit.DAYS);
        return licenseRepository.findInactiveSince(cutoff).stream().map(l -> {
                    long daysInactive = l.getLastActiveAt() != null
                            ? ChronoUnit.DAYS.between(l.getLastActiveAt(), Instant.now()) : days;
                    return AnalyticsDTO.InactiveUser.builder()
                            .userId(l.getUser().getId())
                            .userName(l.getUser().getName())
                            .userEmail(l.getUser().getEmail())
                            .toolId(l.getTool().getId())
                            .toolName(l.getTool().getName())
                            .lastActiveAt(l.getLastActiveAt())
                            .daysInactive(daysInactive)
                            .build();
                }).sorted(Comparator.comparingLong(AnalyticsDTO.InactiveUser::getDaysInactive).reversed())
                .collect(Collectors.toList());
    }

    List<AnalyticsDTO.OptimizationTip> getOptimizationTips() {
        return toolRepository.findAll().stream()
                .filter(t -> t.getTotalSeats() > 0)
                .map(t -> {
                    int assigned   = licenseRepository.countByToolIdAndStatus(t.getId(), License.LicenseStatus.ACTIVE);
                    int util       = (assigned * 100) / t.getTotalSeats();
                    int couldDrop  = t.getTotalSeats() - assigned;
                    if (couldDrop <= 0) return null;
                    BigDecimal saving = t.getCostMonthly()
                            .multiply(BigDecimal.valueOf(couldDrop))
                            .divide(BigDecimal.valueOf(t.getTotalSeats()), 2, RoundingMode.HALF_UP);
                    String priority = util < 40 ? "HIGH" : util < 65 ? "MEDIUM" : "LOW";
                    return AnalyticsDTO.OptimizationTip.builder()
                            .toolId(t.getId()).toolName(t.getName())
                            .suggestion("Remove " + couldDrop + " unused seats (" + util + "% utilization)")
                            .potentialSaving(saving).priority(priority)
                            .build();
                })
                .filter(Objects::nonNull)
                .filter(tip -> tip.getPotentialSaving().compareTo(BigDecimal.TEN) > 0)
                .sorted(Comparator.comparing(AnalyticsDTO.OptimizationTip::getPotentialSaving).reversed())
                .collect(Collectors.toList());
    }
}
