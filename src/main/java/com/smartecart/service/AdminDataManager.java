package com.smartecart.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;

import com.smartecart.dtos.OrderResponse;
import com.smartecart.entity.Order;
import com.smartecart.repository.OrderRepository;
import com.smartecart.util.DtoMapper;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdminDataManager {

    private final OrderRepository orderRepository;
    private final DtoMapper dtoMapper;

    @Cacheable(value = "admin_orders")
    public List<OrderResponse> getCachedAllOrders() {
        return orderRepository.findAll().stream()
                .map(dtoMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "admin_revenue")
    public double getCachedTotalRevenue() {
        Double revenue = orderRepository.getTotalRevenue();
        return revenue != null ? revenue : 0;
    }

    // ⭐ Centralized method to wipe admin metrics when new orders come in
    @Caching(evict = {
        @CacheEvict(value = "admin_orders", allEntries = true),
        @CacheEvict(value = "admin_revenue", allEntries = true)
    })
    public void evictAdminMetricsCache() {
        // Spring AOP clears the admin caches
    }
}