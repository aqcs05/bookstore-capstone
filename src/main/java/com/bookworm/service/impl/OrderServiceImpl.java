package com.bookworm.service.impl;

import com.bookworm.dto.OrderDto;
import com.bookworm.dto.PaginationMeta;
import com.bookworm.dto.PaymentDto;
import com.bookworm.entity.*;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.*;
import com.bookworm.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public OrderDto.Response checkoutOrder(Long userId, OrderDto.CheckoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("No active shopping cart found for user"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BadRequestException("Shopping cart is empty. Cannot checkout.");
        }

        Address shippingAddress = mapToAddressEntity(request.getShippingAddress());

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(shippingAddress)
                .notes(request.getNotes())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            if (book.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for book '" + book.getTitle() + "'. Available: " + book.getStock());
            }

            // Deduct book stock
            book.setStock(book.getStock() - cartItem.getQuantity());
            bookRepository.save(book);

            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .bookTitle(book.getTitle())
                    .unitPrice(book.getPrice())
                    .quantity(cartItem.getQuantity())
                    .totalPrice(itemTotal)
                    .build();
            orderItems.add(orderItem);
        }

        order.setTotalAmount(total);
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Clear cart
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();
        cartRepository.save(cart);

        log.info("Checked out order id: {} for user id: {}", savedOrder.getId(), userId);
        return mapToOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto.ListResponse getOrderHistory(Long userId, OrderStatus status, int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), limit, Sort.by("orderDate").descending());
        Page<Order> orderPage;

        if (status != null) {
            orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        } else {
            orderPage = orderRepository.findByUserId(userId, pageable);
        }

        List<OrderDto.Response> orderDtos = orderPage.getContent().stream()
                .map(OrderServiceImpl::mapToOrderResponse)
                .toList();

        PaginationMeta pagination = PaginationMeta.builder()
                .currentPage(page)
                .totalPages(orderPage.getTotalPages())
                .pageSize(limit)
                .totalItems(orderPage.getTotalElements())
                .build();

        return OrderDto.ListResponse.builder()
                .orders(orderDtos)
                .pagination(pagination)
                .build();
    }

    @Override
    @Transactional
    public OrderDto.Response createDirectOrder(OrderDto.DirectCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        Address shippingAddress = mapToAddressEntity(request.getShippingAddress());

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(shippingAddress)
                .notes(request.getNotes())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderDto.DirectOrderItemRequest itemReq : request.getItems()) {
            Book book = bookRepository.findById(itemReq.getBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + itemReq.getBookId()));

            if (book.getStock() < itemReq.getQuantity()) {
                throw new BadRequestException("Insufficient stock for book '" + book.getTitle() + "'. Available: " + book.getStock());
            }

            book.setStock(book.getStock() - itemReq.getQuantity());
            bookRepository.save(book);

            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .bookTitle(book.getTitle())
                    .unitPrice(book.getPrice())
                    .quantity(itemReq.getQuantity())
                    .totalPrice(itemTotal)
                    .build();
            orderItems.add(orderItem);
        }

        order.setTotalAmount(total);
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        log.info("Created direct order id: {} for user id: {}", savedOrder.getId(), user.getId());
        return mapToOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto.Response getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return mapToOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderDto.Response updateOrderStatus(Long orderId, OrderDto.StatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        order.setStatus(request.getStatus());
        if (request.getTrackingNumber() != null && !request.getTrackingNumber().isBlank()) {
            order.setTrackingNumber(request.getTrackingNumber().trim());
        }

        Order updated = orderRepository.save(order);
        log.info("Updated status for order id: {} to {}", orderId, request.getStatus());
        return mapToOrderResponse(updated);
    }

    @Override
    @Transactional
    public OrderDto.Response cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Cannot cancel order in status '" + order.getStatus() + "'. Order is already in transit or delivered.");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order is already cancelled.");
        }

        // Restock books
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                Book book = item.getBook();
                if (book != null) {
                    book.setStock(book.getStock() + item.getQuantity());
                    bookRepository.save(book);
                }
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        log.info("Cancelled order id: {}", orderId);
        return mapToOrderResponse(updated);
    }

    public static Address mapToAddressEntity(OrderDto.AddressDto dto) {
        if (dto == null) return null;
        return Address.builder()
                .fullName(dto.getFullName().trim())
                .streetAddress(dto.getStreetAddress().trim())
                .city(dto.getCity().trim())
                .state(dto.getState().trim())
                .pincode(dto.getPincode().trim())
                .country(dto.getCountry().trim())
                .phone(dto.getPhone().trim())
                .build();
    }

    public static OrderDto.AddressDto mapToAddressDto(Address entity) {
        if (entity == null) return null;
        return OrderDto.AddressDto.builder()
                .fullName(entity.getFullName())
                .streetAddress(entity.getStreetAddress())
                .city(entity.getCity())
                .state(entity.getState())
                .pincode(entity.getPincode())
                .country(entity.getCountry())
                .phone(entity.getPhone())
                .build();
    }

    public static OrderDto.Response mapToOrderResponse(Order order) {
        if (order == null) return null;

        List<OrderDto.ItemResponse> itemDtos = order.getItems() != null
                ? order.getItems().stream()
                .map(item -> OrderDto.ItemResponse.builder()
                        .id(item.getId())
                        .bookId(item.getBook() != null ? item.getBook().getId() : null)
                        .bookTitle(item.getBookTitle())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .toList()
                : List.of();

        Payment lastSuccessfulPayment = order.getPayments() != null
                ? order.getPayments().stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .findFirst()
                .orElse(order.getPayments().isEmpty() ? null : order.getPayments().get(order.getPayments().size() - 1))
                : null;

        return OrderDto.Response.builder()
                .id(order.getId())
                .userId(order.getUser() != null ? order.getUser().getId() : null)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .shippingAddress(mapToAddressDto(order.getShippingAddress()))
                .items(itemDtos)
                .payment(PaymentServiceImpl.mapToPaymentResponse(lastSuccessfulPayment))
                .trackingNumber(order.getTrackingNumber())
                .notes(order.getNotes())
                .build();
    }
}
