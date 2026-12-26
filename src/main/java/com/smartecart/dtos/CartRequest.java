package com.smartecart.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartRequest {

	//user can access other cart
//    @NotNull
//    private Long userId;

    @NotNull
    private Long productId;

    @Min(1)
    private int quantity;
}