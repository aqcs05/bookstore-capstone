package com.bookworm.dto;

import com.bookworm.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class UserDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "User registration payload")
    public static class RegistrationRequest {
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        @Schema(example = "John Doe")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Schema(example = "john.doe@example.com")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        @Schema(example = "SecureP@ss123")
        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "User login payload")
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Schema(example = "john.doe@example.com")
        private String email;

        @NotBlank(message = "Password is required")
        @Schema(example = "SecureP@ss123")
        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "User profile update payload")
    public static class UpdateRequest {
        @Size(max = 100, message = "Name must not exceed 100 characters")
        @Schema(example = "Johnathan Doe")
        private String name;

        @Email(message = "Invalid email format")
        @Schema(example = "john.doe@example.com")
        private String email;

        @Size(min = 8, message = "Password must be at least 8 characters")
        @Schema(example = "NewP@ssw0rd456")
        private String password;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "User response representation")
    public static class Response {
        @Schema(example = "1")
        private Long id;

        @Schema(example = "John Doe")
        private String name;

        @Schema(example = "john.doe@example.com")
        private String email;

        @Schema(example = "CUSTOMER")
        private UserRole role;

        @Schema(example = "2025-01-15T10:30:00Z")
        private LocalDateTime createdDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Authentication token response")
    public static class AuthResponse {
        @Schema(example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        private String token;

        @Schema(example = "Bearer")
        @Builder.Default
        private String tokenType = "Bearer";

        @Schema(description = "Token validity duration in seconds", example = "86400")
        @Builder.Default
        private Long expiresIn = 86400L;

        private Response user;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Paginated User list response")
    public static class ListResponse {
        private java.util.List<Response> users;
        private PaginationMeta pagination;
    }
}
