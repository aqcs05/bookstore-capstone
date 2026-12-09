package com.bookworm.service.impl;

import com.bookworm.dto.PaymentDto;
import com.bookworm.entity.Order;
import com.bookworm.entity.OrderStatus;
import com.bookworm.entity.Payment;
import com.bookworm.entity.PaymentStatus;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.PaymentFailedException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.OrderRepository;
import com.bookworm.repository.PaymentRepository;
import com.bookworm.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public PaymentDto.Response processPayment(PaymentDto.Request request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + request.getOrderId()));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot process payment for a cancelled order.");
        }

        if (order.getStatus() == OrderStatus.PAID) {
            throw new BadRequestException("Order is already paid.");
        }

        if (order.getTotalAmount().compareTo(request.getAmount()) != 0) {
            throw new BadRequestException("Payment amount (" + request.getAmount() + ") does not match order total amount (" + order.getTotalAmount() + ")");
        }

        // Generate transaction reference
        String timestampStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String shortUuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String txnRef = "TXN_" + request.getPaymentType().name() + "_" + timestampStr + shortUuid;

        Payment payment = Payment.builder()
                .order(order)
                .amount(request.getAmount())
                .paymentType(request.getPaymentType())
                .status(PaymentStatus.SUCCESS)
                .transactionReference(txnRef)
                .paymentDetails(request.getPaymentDetails() != null ? request.getPaymentDetails().toString() : null)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Update order status to PAID
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        log.info("Processed payment id: {} for order id: {} with txnRef: {}", savedPayment.getId(), order.getId(), txnRef);
        return mapToPaymentResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDto.Response getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        return mapToPaymentResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto.Response> getPaymentsByOrderId(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id: " + orderId);
        }
        return paymentRepository.findByOrderId(orderId).stream()
                .map(PaymentServiceImpl::mapToPaymentResponse)
                .toList();
    }

    public static PaymentDto.Response mapToPaymentResponse(Payment payment) {
        if (payment == null) return null;
        return PaymentDto.Response.builder()
                .id(payment.getId())
                .orderId(payment.getOrder() != null ? payment.getOrder().getId() : null)
                .amount(payment.getAmount())
                .paymentType(payment.getPaymentType())
                .status(payment.getStatus())
                .transactionReference(payment.getTransactionReference())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
