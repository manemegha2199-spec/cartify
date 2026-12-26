package com.smartecart.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue
    private Long id;

    private Long userId;

    private double totalAmount;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // ⭐ NEW: Hardcode the address on the order so it doesn't change if the user updates their profile later
    private String shippingAddress;
    private String phone;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @JsonManagedReference    
    private List<OrderItem> items;
}