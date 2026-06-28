package com.ecom.cart.service;

import com.ecom.cart.client.ProductClient;
import com.ecom.cart.dto.CartItemRequest;
import com.ecom.cart.dto.CartItemResponse;
import com.ecom.cart.dto.ProductResponse;
import com.ecom.cart.entity.CartItem;
import com.ecom.cart.repository.CartItemRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartItemRepo cartItemRepo;

    @Autowired
    private ProductClient productClient;

    public boolean addToCart(Long userId, CartItemRequest request) {
        ProductResponse product;
        try {
            product = productClient.getProductById(request.getProductId());
        } catch (Exception e) {
            return false;
        }

        if (product == null || !Boolean.TRUE.equals(product.getActive())) return false;
        if (product.getStockQuantity() < request.getQuantity()) return false;

        Optional<CartItem> existing =
                cartItemRepo.findByUserIdAndProductId(userId, request.getProductId());

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQty = item.getQuantity() + request.getQuantity();
            item.setQuantity(newQty);
            item.setPrice(product.getPrice().multiply(BigDecimal.valueOf(newQty)));
            cartItemRepo.save(item);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(request.getProductId());
            item.setQuantity(request.getQuantity());
            item.setPrice(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cartItemRepo.save(item);
        }
        return true;
    }

    public boolean removeFromCart(Long userId, Long productId) {
        Optional<CartItem> item = cartItemRepo.findByUserIdAndProductId(userId, productId);
        if (item.isEmpty()) return false;
        cartItemRepo.deleteByUserIdAndProductId(userId, productId);
        return true;
    }

    public List<CartItemResponse> getCart(Long userId) {
        return cartItemRepo.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<CartItem> getRawCart(Long userId) {
        return cartItemRepo.findByUserId(userId);
    }

    public void clearCart(Long userId) {
        cartItemRepo.deleteByUserId(userId);
    }

    private CartItemResponse toResponse(CartItem item) {
        CartItemResponse response = new CartItemResponse();
        response.setId(item.getId());
        response.setProductId(item.getProductId());
        response.setQuantity(item.getQuantity());
        response.setPrice(item.getPrice());
        try {
            ProductResponse product = productClient.getProductById(item.getProductId());
            response.setProductName(product.getName());
        } catch (Exception ignored) { }
        return response;
    }
}