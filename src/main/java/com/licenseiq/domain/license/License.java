package com.licenseiq.domain.license;

import com.licenseiq.domain.tool.Tool;
import com.licenseiq.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "licenses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "tool_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class License {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tool_id", nullable = false)
    private Tool tool;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant assignedAt;

    private Instant lastActiveAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LicenseStatus status;

    @Column(name = "assigned_by")
    private UUID assignedBy;

    private Instant revokedAt;

    @Column(name = "revoked_by")
    private UUID revokedBy;

    public enum LicenseStatus { ACTIVE, REVOKED }
}
