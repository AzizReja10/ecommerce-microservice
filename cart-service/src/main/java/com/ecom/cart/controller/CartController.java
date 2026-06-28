package com.ecom.cart.controller;

import com.ecom.cart.dto.CartItemRequest;
import com.ecom.cart.dto.CartItemResponse;
import com.ecom.cart.entity.CartItem;
import com.ecom.cart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(@RequestHeader("X-User-ID") Long userId,
                                            @RequestBody CartItemRequest request) {
        return cartService.addToCart(userId, request)
                ? ResponseEntity.ok("Added to cart")
                : ResponseEntity.badRequest().body("Product unavailable or out of stock");
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<String> removeFromCart(@RequestHeader("X-User-ID") Long userId,
                                                 @PathVariable Long productId) {
        return cartService.removeFromCart(userId, productId)
                ? ResponseEntity.ok("Removed from cart")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Item not found in cart");
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItemResponse>> getCart(@RequestHeader("X-User-ID") Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    // Internal endpoint called by order-service via Feign
    @GetMapping("/internal/{userId}")
    public ResponseEntity<List<CartItem>> getRawCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getRawCart(userId));
    }

    // Internal endpoint called by order-service via Feign after order is placed
    @DeleteMapping("/internal/{userId}/clear")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}