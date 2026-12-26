package com.smartecart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartecart.entity.User;
import com.smartecart.entity.WishlistItem;

public interface WishlistRepository extends JpaRepository<WishlistItem,Long>{

    List<WishlistItem> findByUser(User user);

}