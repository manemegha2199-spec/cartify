package com.smartecart.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.smartecart.dtos.OrderResponse;
import com.smartecart.dtos.ProductDTO;
import com.smartecart.dtos.UserDTO;
import com.smartecart.entity.Order;
import com.smartecart.entity.OrderStatus;
import com.smartecart.repository.OrderRepository;
import com.smartecart.repository.ProductRepository;
import com.smartecart.repository.UserRepository;
import com.smartecart.util.DtoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final DtoMapper dtoMapper;
    private final AdminDataManager adminDataManager; // ⭐ Inject Manager

    public List<OrderResponse> getAllOrders(){
        return adminDataManager.getCachedAllOrders(); // ⭐ Use Cache
    }

    public double getTotalRevenue(){
        return adminDataManager.getCachedTotalRevenue(); // ⭐ Use Cache
    }

    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status){
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        Order saved = orderRepository.save(order);
        
        adminDataManager.evictAdminMetricsCache(); // ⭐ Wipe cache on update
        return dtoMapper.toOrderResponse(saved);
    }

    public List<UserDTO> getAllUsers(){
        return userRepository.findAll().stream().map(dtoMapper::toUserDTO).collect(Collectors.toList());
    }

    public List<ProductDTO> getLowStockProducts(){
        return productRepository.findByQuantityLessThan(5).stream().map(dtoMapper::toProductDTO).collect(Collectors.toList());
    }
}