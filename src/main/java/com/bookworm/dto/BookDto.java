package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

public class BookDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Book creation/update payload")
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        @Schema(example = "The Art of Focus")
        private String title;

        @NotBlank(message = "Author is required")
        @Size(max = 100, message = "Author must not exceed 100 characters")
        @Schema(example = "Arjun Patel")
        private String author;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        @Schema(example = "399.00")
        private BigDecimal price;

        @NotNull(message = "Category ID is required")
        @Schema(example = "1")
        private Long categoryId;

        @NotBlank(message = "Publisher is required")
        @Size(max = 100, message = "Publisher must not exceed 100 characters")
        @Schema(example = "Penguin India")
        private String publisher;

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock cannot be negative")
        @Schema(example = "45")
        private Integer stock;

        @Schema(example = "Practical guide to mastering focus & boosting productivity every day.")
        private String description;

        @Schema(example = "Paperback")
        @Builder.Default
        private BookFormat format = BookFormat.Paperback;

        @Schema(example = "English")
        @Builder.Default
        private String language = "English";

        @Schema(example = "https://images.example.com/books/art-of-focus.jpg")
        private String coverImageUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Book response payload")
    public static class Response {
        @Schema(example = "101")
        private Long id;

        @Schema(example = "The Art of Focus")
        private String title;

        @Schema(example = "Arjun Patel")
        private String author;

        @Schema(example = "399.00")
        private BigDecimal price;

        private CategoryDto.Response category;

        @Schema(example = "1")
        private Long categoryId;

        @Schema(example = "Penguin India")
        private String publisher;

        @Schema(example = "45")
        private Integer stock;

        @Schema(example = "Practical guide to mastering focus & boosting productivity every day.")
        private String description;

        @Schema(example = "Paperback")
        private BookFormat format;

        @Schema(example = "English")
        private String language;

        @Schema(example = "https://images.example.com/books/art-of-focus.jpg")
        private String coverImageUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Paginated list of books response")
    public static class ListResponse {
        private List<Response> books;
        private PaginationMeta pagination;
    }
}
