package com.smartecart.dtos;

import lombok.Data;

@Data
public class OrderItemDTO {
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    
    
}