package com.licenseiq.jobs;

import com.licenseiq.domain.audit.AuditLog;
import com.licenseiq.domain.audit.AuditLogRepository;
import com.licenseiq.domain.license.License;
import com.licenseiq.domain.license.LicenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InactivityDetectionJob {

    private final LicenseRepository licenseRepository;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.inactivity.threshold-days:30}")
    private int thresholdDays;

    @Value("${app.inactivity.auto-revoke-days:60}")
    private int autoRevokeDays;

    // Runs every day at 02:00
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void detectInactivity() {
        log.info("Running inactivity detection job...");

        Instant autoRevokeCutoff = Instant.now().minus(autoRevokeDays, ChronoUnit.DAYS);
        List<License> toAutoRevoke = licenseRepository.findInactiveSince(autoRevokeCutoff);

        int revoked = 0;
        for (License license : toAutoRevoke) {
            license.setStatus(License.LicenseStatus.REVOKED);
            license.setRevokedAt(Instant.now());
            licenseRepository.save(license);

            AuditLog log = AuditLog.builder()
                    .actorName("System")
                    .action("Auto-revoke triggered")
                    .resource(license.getTool().getName() + " → " + license.getUser().getName())
                    .type("WARNING")
                    .build();
            auditLogRepository.save(log);
            revoked++;
        }

        log.info("Inactivity job complete: {} licenses auto-revoked", revoked);
    }
}
