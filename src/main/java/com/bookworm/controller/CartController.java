package com.bookworm.controller;

import com.bookworm.dto.CartDto;
import com.bookworm.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart and cart item management")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "View active user shopping cart", description = "Retrieves the current user's active shopping cart along with all cart items and computed subtotal.")
    public ResponseEntity<CartDto.Response> getCart(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        CartDto.Response response = cartService.getCart(userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    @Operation(summary = "Clear all items from the cart")
    public ResponseEntity<Void> clearCart(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/items")
    @Operation(summary = "Add book to cart", description = "Adds a specified quantity of a book into the current user's cart.")
    public ResponseEntity<CartDto.Response> addItemToCart(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @Valid @RequestBody CartDto.AddItemRequest request
    ) {
        CartDto.Response response = cartService.addItemToCart(userId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<CartDto.Response> updateCartItemQuantity(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @PathVariable("itemId") Long itemId,
            @Valid @RequestBody CartDto.UpdateItemRequest request
    ) {
        CartDto.Response response = cartService.updateCartItemQuantity(userId, itemId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the cart")
    public ResponseEntity<CartDto.Response> removeCartItem(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @PathVariable("itemId") Long itemId
    ) {
        CartDto.Response response = cartService.removeCartItem(userId, itemId);
        return ResponseEntity.ok(response);
    }
}
