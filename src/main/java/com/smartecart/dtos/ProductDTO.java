package com.smartecart.dtos;

import java.io.Serializable; // ⭐ Import this
import com.smartecart.entity.Category;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductDTO implements Serializable { // ⭐ Add implements Serializable
    private static final long serialVersionUID = 1L; // ⭐ Good practice

    private Long id;
    
    @NotBlank(message = "Product name is required")
    private String name;
    
    private String description;
    
    @Min(value = 0, message = "Price cannot be negative")
    private double price;
    
    @Min(value = 0, message = "Quantity cannot be negative")
    private int quantity;
    
    private String imageUrl;
    
    @NotNull(message = "Category is required")
    private Category category;
}