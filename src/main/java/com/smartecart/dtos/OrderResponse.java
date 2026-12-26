package com.smartecart.dtos;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class OrderResponse {
    private Long orderId;
    private Long userId; // ⭐ ADDED: Required for Admin Dashboard filtering
    private String status;
    private Double totalAmount;
    private LocalDateTime createdAt;
    private String shippingAddress;
    private String phone;
    
    private List<OrderItemDTO> items;
}