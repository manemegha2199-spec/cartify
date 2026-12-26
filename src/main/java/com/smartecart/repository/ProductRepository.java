package com.smartecart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.smartecart.entity.Category;
import com.smartecart.entity.Product;

public interface ProductRepository extends JpaRepository<Product,Long>{

    List<Product> findByCategory(Category category);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    // ⭐ LOW STOCK FEATURE
    List<Product> findByQuantityLessThan(int quantity);
}