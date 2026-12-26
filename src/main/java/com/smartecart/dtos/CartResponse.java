package com.smartecart.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private String username;

    private List<CartItemDTO> items;

    private double grandTotal;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CartItemDTO {

        private Long productId;
        private String productName;
        private int quantity;
        private double price;
        private double subTotal;
    }
}