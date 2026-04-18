package com.licenseiq.security;

import com.licenseiq.common.ApiResponse;
import com.licenseiq.domain.user.User;
import com.licenseiq.domain.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil               jwtUtil;
    @GetMapping("/isValid")
    public boolean isValidToken(@RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }

        String token = authHeader.substring(7);
        return jwtUtil.isValid(token);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        PasswordEncoder encoder =new BCryptPasswordEncoder();;

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );
            UserPrincipal principal = (UserPrincipal) auth.getPrincipal();

            String accessToken  = jwtUtil.generateAccessToken(principal);
            String refreshToken = jwtUtil.generateRefreshToken(principal);

            AuthResponse response = AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .userId(principal.getId().toString())
                    .name(principal.getName())
                    .email(principal.getEmail())
                    .role(principal.getRole())
                    .build();

            return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
        } catch (Exception e) {
            System.out.println(req.getEmail()+" " +req.getPassword());
            e.printStackTrace(); // 👈 DO THIS
            throw e;
        }

    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody RefreshRequest req) {
        if (!jwtUtil.isValid(req.getRefreshToken())) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid or expired refresh token"));
        }
        // Re-issue tokens from claims
        var claims      = jwtUtil.parseToken(req.getRefreshToken());
        var fakePrincipal = new UserPrincipal(
            com.licenseiq.domain.user.User.builder()
                .id(java.util.UUID.fromString(claims.getSubject()))
                .name(claims.get("name", String.class))
                .email(claims.get("email", String.class))
                .role(User.Role.valueOf(claims.get("role", String.class)))
                .password("")
                .status(User.UserStatus.ACTIVE)
                .build()
        );
        String newAccess  = jwtUtil.generateAccessToken(fakePrincipal);
        String newRefresh = jwtUtil.generateRefreshToken(fakePrincipal);

        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", AuthResponse.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .userId(fakePrincipal.getId().toString())
                .name(fakePrincipal.getName())
                .email(fakePrincipal.getEmail())
                .role(fakePrincipal.getRole())
                .build()));
    }

    // ── DTOs ─────────────────────────────────────────────────────────────

    @Data
    public static class LoginRequest {
        @Email   @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class RefreshRequest {
        @NotBlank private String refreshToken;
    }

    @Data
    @Builder
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String userId;
        private String name;
        private String email;
        private String role;
    }
}
