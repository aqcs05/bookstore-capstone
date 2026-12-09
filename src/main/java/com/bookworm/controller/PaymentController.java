package com.bookworm.controller;

import com.bookworm.dto.PaymentDto;
import com.bookworm.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing, transaction verification, and receipt generation")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/payments")
    @Operation(summary = "Process payment for an order", description = "Submits payment for an existing order using Credit Card, Debit Card, NetBanking, or UPI.")
    public ResponseEntity<PaymentDto.Response> processPayment(@Valid @RequestBody PaymentDto.Request request) {
        PaymentDto.Response response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/payments/{id}")
    @Operation(summary = "Get payment details by payment ID")
    public ResponseEntity<PaymentDto.Response> getPaymentById(@PathVariable("id") Long id) {
        PaymentDto.Response response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders/{orderId}/payments")
    @Operation(summary = "Get payment history for a specific order")
    public ResponseEntity<List<PaymentDto.Response>> getPaymentsByOrderId(@PathVariable("orderId") Long orderId) {
        List<PaymentDto.Response> payments = paymentService.getPaymentsByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }
}
