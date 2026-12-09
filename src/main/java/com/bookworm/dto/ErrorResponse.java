package com.bookworm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standardized error response payload")
public class ErrorResponse {

    @Schema(description = "HTTP Status Code", example = "400")
    private Integer statusCode;

    @Schema(description = "Human-readable error message", example = "Invalid input or requested item not found")
    private String message;

    @Schema(description = "HTTP Error reason phrase", example = "Bad Request")
    private String error;

    @Schema(description = "Timestamp when error occurred", example = "2025-01-20T15:00:00Z")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
