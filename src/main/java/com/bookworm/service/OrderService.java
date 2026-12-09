package com.bookworm.service;

import com.bookworm.dto.OrderDto;
import com.bookworm.entity.OrderStatus;

public interface OrderService {
    OrderDto.Response checkoutOrder(Long userId, OrderDto.CheckoutRequest request);
    OrderDto.ListResponse getOrderHistory(Long userId, OrderStatus status, int page, int limit);
    OrderDto.Response createDirectOrder(OrderDto.DirectCreateRequest request);
    OrderDto.Response getOrderById(Long orderId);
    OrderDto.Response updateOrderStatus(Long orderId, OrderDto.StatusUpdateRequest request);
    OrderDto.Response cancelOrder(Long orderId);
}
