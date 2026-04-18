package com.licenseiq.domain.license;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LicenseRepository extends JpaRepository<License, UUID> {

    List<License> findByUserId(UUID userId);

    List<License> findByToolId(UUID toolId);

    List<License> findByStatus(License.LicenseStatus status);

    Optional<License> findByUserIdAndToolId(UUID userId, UUID toolId);

    boolean existsByUserIdAndToolIdAndStatus(UUID userId, UUID toolId, License.LicenseStatus status);

    @Query("SELECT COUNT(l) FROM License l WHERE l.user.id = :userId AND l.status = :status")
    int countByUserIdAndStatus(UUID userId, License.LicenseStatus status);

    @Query("SELECT COUNT(l) FROM License l WHERE l.tool.id = :toolId AND l.status = :status")
    int countByToolIdAndStatus(UUID toolId, License.LicenseStatus status);

    @Query("SELECT l FROM License l WHERE l.status = 'ACTIVE' AND l.lastActiveAt < :cutoff")
    List<License> findInactiveSince(Instant cutoff);

    @Query("SELECT l FROM License l JOIN FETCH l.user JOIN FETCH l.tool WHERE l.status = 'ACTIVE'")
    List<License> findAllActiveWithDetails();
}
