package com.smartecart.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartecart.dtos.OrderResponse;
import com.smartecart.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponse placeOrder(@AuthenticationPrincipal UserDetails user){
        return orderService.placeOrder(user.getUsername());
    }

    // ⭐ NEW: Process order from locked reservations
    @PostMapping("/from-reservations")
    public OrderResponse placeOrderFromReservations(
            @AuthenticationPrincipal UserDetails user, 
            @RequestBody List<Long> reservationIds) {
        return orderService.placeOrderFromReservations(user.getUsername(), reservationIds);
    }

    @GetMapping
    public List<OrderResponse> getOrders(@AuthenticationPrincipal UserDetails user){
        return orderService.getOrders(user.getUsername());
    }

    @PutMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(@AuthenticationPrincipal UserDetails user, @PathVariable Long orderId) {
        return orderService.cancelMyOrder(user.getUsername(), orderId);
    }
}