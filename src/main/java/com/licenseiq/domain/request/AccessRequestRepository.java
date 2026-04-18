package com.licenseiq.domain.request;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AccessRequestRepository extends JpaRepository<AccessRequest, UUID> {

    @Query("SELECT r FROM AccessRequest r JOIN FETCH r.user JOIN FETCH r.tool ORDER BY r.createdAt DESC")
    List<AccessRequest> findAllWithDetails();

    List<AccessRequest> findByUserId(UUID userId);

    List<AccessRequest> findByStatus(AccessRequest.RequestStatus status);
    int countByToolIdAndStatus(UUID toolId, AccessRequest.RequestStatus status);
}
