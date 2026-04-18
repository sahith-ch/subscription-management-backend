package com.licenseiq.domain.credential;

import com.licenseiq.common.Audited;
import com.licenseiq.common.ResourceNotFoundException;
import com.licenseiq.config.EncryptionService;
import com.licenseiq.domain.tool.Tool;
import com.licenseiq.domain.tool.ToolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class CredentialService {

    private final CredentialRepository credentialRepository;
    private final ToolRepository toolRepository;
    private final EncryptionService encryptionService;

    List<CredentialDTO.Response> findAll() {
        return credentialRepository.findAll().stream()
                .map(c -> CredentialDTO.Response.builder()
                        .id(c.getId())
                        .toolId(c.getTool().getId())
                        .toolName(c.getTool().getName())
                        .keyName(c.getKeyName())
                        .maskedValue("•".repeat(20))
                        .ownerId(c.getOwnerId())
                        .createdAt(c.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Audited(action = "Credential revealed", type = "INFO")
    CredentialDTO.RevealResponse reveal(UUID id) {
        Credential c = credentialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credential", id));
        return CredentialDTO.RevealResponse.builder()
                .id(c.getId())
                .keyName(c.getKeyName())
                .plainValue(encryptionService.decrypt(c.getEncryptedValue()))
                .build();
    }

    @Transactional
    CredentialDTO.Response create(CredentialDTO.CreateRequest req) {
        Tool tool = toolRepository.findById(req.getToolId())
                .orElseThrow(() -> new ResourceNotFoundException("Tool", req.getToolId()));
        Credential cred = Credential.builder()
                .tool(tool)
                .keyName(req.getKeyName())
                .encryptedValue(encryptionService.encrypt(req.getValue()))
                .ownerId(req.getOwnerId())
                .build();
        Credential saved = credentialRepository.save(cred);
        return CredentialDTO.Response.builder()
                .id(saved.getId()).toolId(tool.getId()).toolName(tool.getName())
                .keyName(saved.getKeyName()).maskedValue("•".repeat(20))
                .ownerId(saved.getOwnerId()).createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional
    void delete(UUID id) {
        if (!credentialRepository.existsById(id)) throw new ResourceNotFoundException("Credential", id);
        credentialRepository.deleteById(id);
    }
}
