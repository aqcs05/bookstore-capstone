package com.bookworm.controller;

import com.bookworm.dto.OrderDto;
import com.bookworm.entity.OrderStatus;
import com.bookworm.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order placement, checkout, order history, and tracking")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @Operation(summary = "Checkout active cart and create order",
               description = "Transforms the active cart into a confirmed order, calculates total amount, validates stock availability, and sets status to PENDING.")
    public ResponseEntity<OrderDto.Response> checkoutOrder(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @Valid @RequestBody OrderDto.CheckoutRequest request
    ) {
        OrderDto.Response response = orderService.checkoutOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "View order history", description = "Retrieves the paginated order history for the authenticated user.")
    public ResponseEntity<OrderDto.ListResponse> getOrderHistory(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @RequestParam(name = "status", required = false) OrderStatus status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        OrderDto.ListResponse response = orderService.getOrderHistory(userId, status, page, limit);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create an order directly (Direct Order / Admin)")
    public ResponseEntity<OrderDto.Response> createDirectOrder(@Valid @RequestBody OrderDto.DirectCreateRequest request) {
        OrderDto.Response response = orderService.createDirectOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details by ID")
    public ResponseEntity<OrderDto.Response> getOrderById(@PathVariable("id") Long id) {
        OrderDto.Response response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update order status (Admin / System)")
    public ResponseEntity<OrderDto.Response> updateOrderStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody OrderDto.StatusUpdateRequest request
    ) {
        OrderDto.Response response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order")
    public ResponseEntity<OrderDto.Response> cancelOrder(@PathVariable("id") Long id) {
        OrderDto.Response response = orderService.cancelOrder(id);
        return ResponseEntity.ok(response);
    }
}
