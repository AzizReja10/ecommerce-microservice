package com.ecom.order.service;

import com.ecom.order.client.CartClient;
import com.ecom.order.client.ProductClient;
import com.ecom.order.dto.CartItemDTO;
import com.ecom.order.dto.OrderItemsDTO;
import com.ecom.order.dto.OrderResponse;
import com.ecom.order.dto.ProductDTO;
import com.ecom.order.entity.Order;
import com.ecom.order.entity.OrderItem;
import com.ecom.order.entity.OrderStatus;
import com.ecom.order.repository.OrderRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private CartClient cartClient;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private OrderRepo orderRepo;

    public Optional<OrderResponse> createOrder(Long userId) {
        // 1. Fetch cart items from cart-service
        List<CartItemDTO> cartItems = cartClient.getRawCart(userId);
        if (cartItems == null || cartItems.isEmpty()) {
            return Optional.empty();
        }

        // 2. Build order
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.CONFIRMED);

        // 3. Build order items with product snapshot
        List<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
            ProductDTO product = productClient.getProductById(cartItem.getProductId());
            OrderItem item = new OrderItem();
            item.setProductId(cartItem.getProductId());
            item.setProductName(product.getName());
            item.setQuantity(cartItem.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            item.setOrder(order);
            return item;
        }).toList();

        // 4. Calculate total
        BigDecimal total = orderItems.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);
        order.setItems(orderItems);

        // 5. Save order
        Order saved = orderRepo.save(order);

        // 6. Clear cart
        cartClient.clearCart(userId);

        return Optional.of(mapToResponse(saved));
    }

    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepo.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemsDTO> itemDTOs = order.getItems().stream()
                .map(item -> new OrderItemsDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                )).toList();

        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                itemDTOs,
                order.getCreatedAt()
        );
    }
}