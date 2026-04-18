package com.licenseiq.domain.audit;

import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

class AuditLogDTO {
    @lombok.Data
    @Builder
    static class Response {
        private UUID id;
        private UUID actorId;
        private String actorName;
        private String action;
        private String resource;
        private String type;
        private Instant createdAt;

        static Response from(AuditLog l) {
            return Response.builder()
                    .id(l.getId()).actorId(l.getActorId()).actorName(l.getActorName())
                    .action(l.getAction()).resource(l.getResource())
                    .type(l.getType()).createdAt(l.getCreatedAt())
                    .build();
        }
    }

    @lombok.Data
    @Builder
    static class PageResponse {
        private List<Response> logs;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
    }
}
