package com.bookworm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CartDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Add item to cart request")
    public static class AddItemRequest {
        @NotNull(message = "Book ID is required")
        @Schema(example = "101")
        private Long bookId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Schema(example = "2")
        @Builder.Default
        private Integer quantity = 1;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Update cart item quantity request")
    public static class UpdateItemRequest {
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Schema(example = "3")
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Cart Item representation")
    public static class ItemResponse {
        @Schema(example = "10")
        private Long id;

        @Schema(example = "301")
        private Long cartId;

        @Schema(example = "101")
        private Long bookId;

        private BookDto.Response book;

        @Schema(example = "2")
        private Integer quantity;

        @Schema(example = "399.00")
        private BigDecimal itemPrice;

        @Schema(example = "798.00")
        private BigDecimal subTotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Active cart details response")
    public static class Response {
        @Schema(example = "301")
        private Long id;

        @Schema(example = "1")
        private Long userId;

        @Schema(example = "2025-01-20T14:22:10Z")
        private LocalDateTime createdDate;

        private List<ItemResponse> items;

        @Schema(example = "3")
        private Integer totalItems;

        @Schema(example = "1057.00")
        private BigDecimal totalAmount;
    }
}
