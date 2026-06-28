package com.ecom.order.client;

import com.ecom.order.dto.CartItemDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "cart-service", url = "${app.cart-service.url}")
public interface CartClient {

    @GetMapping("/cart/internal/{userId}")
    List<CartItemDTO> getRawCart(@PathVariable Long userId);

    @DeleteMapping("/cart/internal/{userId}/clear")
    void clearCart(@PathVariable Long userId);
}