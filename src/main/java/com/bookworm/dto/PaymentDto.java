package com.bookworm.dto;

import com.bookworm.entity.PaymentStatus;
import com.bookworm.entity.PaymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Method specific payment details")
    public static class DetailsDto {
        @Schema(example = "user@okhdfcbank")
        private String upiId;

        @Schema(example = "tok_visa_4242424242424242")
        private String cardToken;

        @Schema(example = "HDFC")
        private String bankCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Payment processing request payload")
    public static class Request {
        @NotNull(message = "Order ID is required")
        @Schema(example = "5001")
        private Long orderId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Schema(example = "1057.00")
        private BigDecimal amount;

        @NotNull(message = "Payment type is required")
        @Schema(example = "UPI")
        private PaymentType paymentType;

        private DetailsDto paymentDetails;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Payment transaction response")
    public static class Response {
        @Schema(example = "9001")
        private Long id;

        @Schema(example = "5001")
        private Long orderId;

        @Schema(example = "1057.00")
        private BigDecimal amount;

        @Schema(example = "UPI")
        private PaymentType paymentType;

        @Schema(example = "SUCCESS")
        private PaymentStatus status;

        @Schema(example = "TXN_UPI_202501201505321")
        private String transactionReference;

        @Schema(example = "2025-01-20T15:05:32Z")
        private LocalDateTime paymentDate;
    }
}
