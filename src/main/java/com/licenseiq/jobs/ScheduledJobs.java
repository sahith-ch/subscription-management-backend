package com.licenseiq.jobs;

import com.licenseiq.domain.audit.AuditLog;
import com.licenseiq.domain.audit.AuditLogRepository;
import com.licenseiq.domain.tool.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
class RenewalAlertJob {

    private final ToolRepository     toolRepository;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.renewal.alert-days:14}")
    private int alertDays;

    // Runs every day at 08:00
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void checkRenewals() {
        log.info("Running renewal alert job...");

        LocalDate deadline = LocalDate.now().plusDays(alertDays);
        List<Tool> upcoming = toolRepository.findRenewingSoon(deadline);

        for (Tool tool : upcoming) {
            long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), tool.getRenewalDate());

            AuditLog entry = AuditLog.builder()
                    .actorName("System")
                    .action("Renewal alert")
                    .resource(tool.getName() + " renews in " + daysUntil + " days — $"
                            + tool.getCostMonthly() + "/mo")
                    .type(daysUntil <= 3 ? "DANGER" : "WARNING")
                    .build();
            auditLogRepository.save(entry);

            log.info("Renewal alert: {} renews in {} days", tool.getName(), daysUntil);
        }

        log.info("Renewal alert job complete: {} tools flagged", upcoming.size());
    }
}
