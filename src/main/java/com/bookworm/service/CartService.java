package com.bookworm.service;

import com.bookworm.dto.CartDto;

public interface CartService {
    CartDto.Response getCart(Long userId);
    void clearCart(Long userId);
    CartDto.Response addItemToCart(Long userId, CartDto.AddItemRequest request);
    CartDto.Response updateCartItemQuantity(Long userId, Long itemId, CartDto.UpdateItemRequest request);
    CartDto.Response removeCartItem(Long userId, Long itemId);
}
