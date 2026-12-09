package com.bookworm.service.impl;

import com.bookworm.dto.CartDto;
import com.bookworm.entity.Book;
import com.bookworm.entity.Cart;
import com.bookworm.entity.CartItem;
import com.bookworm.entity.User;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CartItemRepository;
import com.bookworm.repository.CartRepository;
import com.bookworm.repository.UserRepository;
import com.bookworm.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CartDto.Response getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapToCartResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cleared cart for user id: {}", userId);
    }

    @Override
    @Transactional
    public CartDto.Response addItemToCart(Long userId, CartDto.AddItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));

        if (book.getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock for book '" + book.getTitle() + "'. Available: " + book.getStock());
        }

        CartItem item = cartItemRepository.findByCartIdAndBookId(cart.getId(), book.getId())
                .orElse(null);

        if (item != null) {
            int newQuantity = item.getQuantity() + request.getQuantity();
            if (book.getStock() < newQuantity) {
                throw new BadRequestException("Cannot add " + request.getQuantity() + " more items. Total requested: " + newQuantity + ", Available stock: " + book.getStock());
            }
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .book(book)
                    .quantity(request.getQuantity())
                    .build();
            cartItemRepository.save(newItem);
        }

        Cart updatedCart = cartRepository.findById(cart.getId()).orElse(cart);
        return mapToCartResponse(updatedCart);
    }

    @Override
    @Transactional
    public CartDto.Response updateCartItemQuantity(Long userId, Long itemId, CartDto.UpdateItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Item does not belong to the user's cart");
        }

        if (item.getBook().getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock for book '" + item.getBook().getTitle() + "'. Available: " + item.getBook().getStock());
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        Cart updatedCart = cartRepository.findById(cart.getId()).orElse(cart);
        return mapToCartResponse(updatedCart);
    }

    @Override
    @Transactional
    public CartDto.Response removeCartItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Item does not belong to the user's cart");
        }

        cartItemRepository.delete(item);
        Cart updatedCart = cartRepository.findById(cart.getId()).orElse(cart);
        return mapToCartResponse(updatedCart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                    Cart newCart = Cart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }

    public static CartDto.Response mapToCartResponse(Cart cart) {
        List<CartItem> items = cart.getItems() != null ? cart.getItems() : List.of();

        List<CartDto.ItemResponse> itemDtos = items.stream()
                .map(item -> CartDto.ItemResponse.builder()
                        .id(item.getId())
                        .cartId(cart.getId())
                        .bookId(item.getBook().getId())
                        .book(BookServiceImpl.mapToBookResponse(item.getBook()))
                        .quantity(item.getQuantity())
                        .itemPrice(item.getItemPrice())
                        .subTotal(item.getSubTotal())
                        .build())
                .toList();

        int totalItems = items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        BigDecimal totalAmount = items.stream()
                .map(CartItem::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDto.Response.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .createdDate(cart.getCreatedDate())
                .items(itemDtos)
                .totalItems(totalItems)
                .totalAmount(totalAmount)
                .build();
    }
}
