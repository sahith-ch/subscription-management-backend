package com.licenseiq.domain.tool;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ToolRepository extends JpaRepository<Tool, UUID> {

    List<Tool> findByStatus(Tool.ToolStatus status);

    @Query("SELECT t FROM Tool t WHERE t.renewalDate <= :deadline AND t.status <> 'INACTIVE'")
    List<Tool> findRenewingSoon(LocalDate deadline);
}
