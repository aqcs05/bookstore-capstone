package com.bookworm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class CategoryDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Category creation/update request")
    public static class CreateRequest {
        @NotBlank(message = "Category name is required")
        @Size(max = 100, message = "Category name must not exceed 100 characters")
        @Schema(example = "Science Fiction")
        private String name;

        @Schema(example = "Books featuring futuristic science, space exploration, and time travel.")
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Category response payload")
    public static class Response {
        @Schema(example = "1")
        private Long id;

        @Schema(example = "Science Fiction")
        private String name;

        @Schema(example = "Books featuring futuristic science, space exploration, and time travel.")
        private String description;
    }
}
