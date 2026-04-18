package com.licenseiq.domain.license;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

class LicenseDTO {

    @lombok.Data
    @Builder
    static class Response {
        private UUID id;
        private UUID userId;
        private String userName;
        private String userEmail;
        private UUID toolId;
        private String toolName;
        private String toolAbbr;
        private Instant assignedAt;
        private Instant lastActiveAt;
        private License.LicenseStatus status;

        static Response from(License l) {
            return Response.builder()
                    .id(l.getId())
                    .userId(l.getUser().getId())
                    .userName(l.getUser().getName())
                    .userEmail(l.getUser().getEmail())
                    .toolId(l.getTool().getId())
                    .toolName(l.getTool().getName())
                    .toolAbbr(l.getTool().getAbbr())
                    .assignedAt(l.getAssignedAt())
                    .lastActiveAt(l.getLastActiveAt())
                    .status(l.getStatus())
                    .build();
        }
    }

    @lombok.Data
    static class AssignRequest {
        @NotNull
        private UUID userId;
        @NotNull
        private UUID toolId;
    }
}
