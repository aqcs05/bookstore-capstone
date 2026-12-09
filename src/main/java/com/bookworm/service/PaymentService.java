package com.bookworm.service;

import com.bookworm.dto.PaymentDto;

import java.util.List;

public interface PaymentService {
    PaymentDto.Response processPayment(PaymentDto.Request request);
    PaymentDto.Response getPaymentById(Long paymentId);
    List<PaymentDto.Response> getPaymentsByOrderId(Long orderId);
}
