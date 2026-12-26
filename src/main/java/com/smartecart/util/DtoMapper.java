package com.smartecart.util;

import com.smartecart.dtos.*;
import com.smartecart.entity.*;
import org.springframework.stereotype.Component;
import java.util.stream.Collectors;

@Component
public class DtoMapper {

    public UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name().replace("ROLE_", ""));
        dto.setAddress(user.getAddress());
        dto.setPhone(user.getPhone());
        dto.setLastActive(user.getLastActive());
        return dto;
    }

    public ProductDTO toProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setImageUrl(product.getImageUrl());
        dto.setCategory(product.getCategory());
        return dto;
    }

    public WishlistItemDTO toWishlistItemDTO(WishlistItem item) {
        WishlistItemDTO dto = new WishlistItemDTO();
        dto.setId(item.getId());
        dto.setProduct(toProductDTO(item.getProduct()));
        return dto;
    }

    public OrderResponse toOrderResponse(Order order) {
        OrderResponse res = new OrderResponse();
        res.setOrderId(order.getId());
        res.setUserId(order.getUserId()); // ⭐ ADDED: Map the userId
        res.setTotalAmount(order.getTotalAmount());
        res.setStatus(order.getStatus().name());
        res.setCreatedAt(order.getCreatedAt());
        res.setShippingAddress(order.getShippingAddress());
        res.setPhone(order.getPhone());

        res.setItems(order.getItems().stream().map(item -> {
            OrderItemDTO dto = new OrderItemDTO();
            dto.setProductName(item.getProduct().getName());
            dto.setQuantity(item.getQuantity());
            dto.setUnitPrice(item.getPrice());
            return dto;
        }).collect(Collectors.toList()));

        return res;
    }
}