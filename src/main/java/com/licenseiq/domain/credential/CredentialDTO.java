package com.licenseiq.domain.credential;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

class CredentialDTO {

    @lombok.Data
    @Builder
    static class Response {
        private UUID id;
        private UUID toolId;
        private String toolName;
        private String keyName;
        private String maskedValue;
        private UUID ownerId;
        private Instant createdAt;
    }

    @lombok.Data
    @Builder
    static class RevealResponse {
        private UUID id;
        private String keyName;
        private String plainValue;
    }

    @lombok.Data
    static class CreateRequest {
        @NotNull
        private UUID toolId;
        @NotBlank
        private String keyName;
        @NotBlank
        private String value;
        private UUID ownerId;
    }
}
