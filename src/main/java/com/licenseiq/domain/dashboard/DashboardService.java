package com.licenseiq.domain.dashboard;

import com.licenseiq.domain.request.AccessRequest;
import com.licenseiq.domain.tool.Tool;
import com.licenseiq.domain.tool.ToolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.licenseiq.domain.request.AccessRequestRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ToolRepository toolRepository;
    private final AccessRequestRepository requestRepository;

    public DashboardStatsDto getStats() {
        List<Tool> tools = toolRepository.findAll();

        int totalSpend = tools.stream()
                .map(Tool::getCostMonthly)
                .reduce(BigDecimal.ZERO, BigDecimal::add).intValue();
        int totalLicenses = tools.stream().mapToInt(Tool::getTotalSeats).sum();

        int assigned = tools.stream()
                .mapToInt(t -> requestRepository.countByToolIdAndStatus(
                        t.getId(),
                        AccessRequest.RequestStatus.APPROVED
                ))
                .sum();
        int util          = totalLicenses == 0 ? 0 : Math.round((float) assigned / totalLicenses * 100);

        int wasted        = tools.stream()
                .mapToInt(t -> {
                    int a = requestRepository.countByToolIdAndStatus(
                            t.getId(),
                            AccessRequest.RequestStatus.APPROVED
                    );

                    int total = t.getTotalSeats();

                    if (total == 0) return 0;

                    BigDecimal usageRatio = BigDecimal.valueOf(a)
                            .divide(BigDecimal.valueOf(total), 2, java.math.RoundingMode.HALF_UP);

                    BigDecimal unusedRatio = BigDecimal.ONE.subtract(usageRatio);

                    BigDecimal w = t.getCostMonthly().multiply(unusedRatio);

                    return w.intValue(); // or use BigDecimal everywhere if you're serious
                })
                .sum();
        int pendingCount  = (int) requestRepository.findByStatus(AccessRequest.RequestStatus.PENDING).stream().count();

        return new DashboardStatsDto(totalSpend, totalLicenses, assigned, util, wasted, tools.size(), pendingCount);
    }
}
