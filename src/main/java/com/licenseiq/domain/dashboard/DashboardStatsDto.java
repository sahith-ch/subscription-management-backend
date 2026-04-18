package com.licenseiq.domain.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardStatsDto {
    private int totalMonthlySpend;
    private int totalLicenses;
    private int assignedLicenses;
    private int utilization;       // percent
    private int wastedSpend;
    private int totalTools;
    private int pendingRequests;
}
