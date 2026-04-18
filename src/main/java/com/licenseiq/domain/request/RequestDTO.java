package com.licenseiq.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

class RequestDTO {

    @lombok.Data
    @Builder
    static class Response {
        private UUID id;
        private UUID userId;
        private String userName;
        private UUID toolId;
        private String toolName;
        private String reason;
        private AccessRequest.RequestStatus status;
        private Instant createdAt;
        private Instant reviewedAt;

        static Response from(AccessRequest r) {
            return Response.builder()
                    .id(r.getId())
                    .userId(r.getUser().getId())
                    .userName(r.getUser().getName())
                    .toolId(r.getTool().getId())
                    .toolName(r.getTool().getName())
                    .reason(r.getReason())
                    .status(r.getStatus())
                    .createdAt(r.getCreatedAt())
                    .reviewedAt(r.getReviewedAt())
                    .build();
        }
    }

    @lombok.Data
    static class CreateRequest {
        @NotNull
        private UUID toolId;
        @NotBlank
        private String reason;
    }
}
