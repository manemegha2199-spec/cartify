package com.smartecart.dtos;

import lombok.Data;

@Data
public class ReviewRequest {
    private int rating;
    private String comment;
}