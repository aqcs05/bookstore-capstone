package com.bookworm.dto;

import com.bookworm.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Shipping Address representation")
    public static class AddressDto {
        @NotBlank(message = "Full name is required")
        @Schema(example = "John Doe")
        private String fullName;

        @NotBlank(message = "Street address is required")
        @Schema(example = "123 Library Lane, Apt 4B")
        private String streetAddress;

        @NotBlank(message = "City is required")
        @Schema(example = "Mumbai")
        private String city;

        @NotBlank(message = "State is required")
        @Schema(example = "Maharashtra")
        private String state;

        @NotBlank(message = "Pincode is required")
        @Schema(example = "400001")
        private String pincode;

        @NotBlank(message = "Country is required")
        @Schema(example = "India")
        private String country;

        @NotBlank(message = "Phone number is required")
        @Schema(example = "+91 9876543210")
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Cart checkout request")
    public static class CheckoutRequest {
        @NotNull(message = "Shipping address is required")
        @Valid
        private AddressDto shippingAddress;

        @Schema(example = "Please leave package with security if unavailable.")
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Direct order item request")
    public static class DirectOrderItemRequest {
        @NotNull(message = "Book ID is required")
        @Schema(example = "101")
        private Long bookId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Schema(example = "1")
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Direct order creation request")
    public static class DirectCreateRequest {
        @NotNull(message = "User ID is required")
        @Schema(example = "1")
        private Long userId;

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        private List<DirectOrderItemRequest> items;

        @NotNull(message = "Shipping address is required")
        @Valid
        private AddressDto shippingAddress;

        @Schema(example = "Urgent delivery requested")
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Order status update request")
    public static class StatusUpdateRequest {
        @NotNull(message = "Order status is required")
        @Schema(example = "SHIPPED")
        private OrderStatus status;

        @Schema(example = "TRK-BW-987654321")
        private String trackingNumber;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Order item response")
    public static class ItemResponse {
        @Schema(example = "801")
        private Long id;

        @Schema(example = "101")
        private Long bookId;

        @Schema(example = "The Art of Focus")
        private String bookTitle;

        @Schema(example = "399.00")
        private BigDecimal unitPrice;

        @Schema(example = "2")
        private Integer quantity;

        @Schema(example = "798.00")
        private BigDecimal totalPrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Order response representation")
    public static class Response {
        @Schema(example = "5001")
        private Long id;

        @Schema(example = "1")
        private Long userId;

        @Schema(example = "1057.00")
        private BigDecimal totalAmount;

        @Schema(example = "PAID")
        private OrderStatus status;

        @Schema(example = "2025-01-20T15:00:00Z")
        private LocalDateTime orderDate;

        private AddressDto shippingAddress;

        private List<ItemResponse> items;

        private PaymentDto.Response payment;

        @Schema(example = "TRK-BW-987654321")
        private String trackingNumber;

        @Schema(example = "Please leave package with security if unavailable.")
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Paginated list of orders response")
    public static class ListResponse {
        private List<Response> orders;
        private PaginationMeta pagination;
    }
}
