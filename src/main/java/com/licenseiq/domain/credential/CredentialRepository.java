package com.licenseiq.domain.credential;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
interface CredentialRepository extends JpaRepository<Credential, UUID> {
    List<Credential> findByToolId(UUID toolId);
}
