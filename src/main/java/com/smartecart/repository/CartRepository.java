package com.smartecart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartecart.entity.CartItem;
import com.smartecart.entity.Product;
import com.smartecart.entity.User;

public interface CartRepository extends JpaRepository<CartItem,Long> {

    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndProduct(User user, Product product);
}