package com.smartecart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.smartecart.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
	List<Order> findByUserId(Long userId);
	
	@Query("SELECT SUM(o.totalAmount) FROM Order o")
	Double getTotalRevenue();
}