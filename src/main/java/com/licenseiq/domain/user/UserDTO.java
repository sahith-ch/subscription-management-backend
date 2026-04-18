package com.licenseiq.domain.user;

import com.licenseiq.domain.user.User.Role;
import com.licenseiq.domain.user.User.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

public class UserDTO {

    @Data
    @Builder
    public static class Response {
        private UUID       id;
        private String     name;
        private String     email;
        private Role       role;
        private String     department;
        private UserStatus status;
        private Instant    createdAt;
        private int        toolCount;

        public static Response from(User u) {
            return Response.builder()
                    .id(u.getId()).name(u.getName()).email(u.getEmail())
                    .role(u.getRole()).department(u.getDepartment())
                    .status(u.getStatus()).createdAt(u.getCreatedAt())
                    .build();
        }
    }

    @Data
    public static class InviteRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Valid email is required")
        @NotBlank
        private String email;

        @NotNull(message = "Role is required")
        private Role role;

        private String department;
    }

    @Data
    public static class UpdateRequest {
        private String     name;
        private String     department;
        private Role       role;
        private UserStatus status;
    }
}
