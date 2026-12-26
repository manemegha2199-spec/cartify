package com.smartecart.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.smartecart.dtos.OrderResponse;
import com.smartecart.dtos.ProductDTO;
import com.smartecart.dtos.UserDTO;
import com.smartecart.entity.OrderStatus;
import com.smartecart.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor

@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	private final AdminService adminService;

	@GetMapping("/orders")
	public ResponseEntity<List<OrderResponse>> getOrders() {
		return ResponseEntity.ok(adminService.getAllOrders());
	}

	@PutMapping("/orders/{id}/status")
	public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
		return ResponseEntity.ok(adminService.updateOrderStatus(id, status));
	}

	@GetMapping("/users")
	public ResponseEntity<List<UserDTO>> getUsers() {
		return ResponseEntity.ok(adminService.getAllUsers());
	}

	@GetMapping("/low-stock")
	public ResponseEntity<List<ProductDTO>> getLowStock() {
		return ResponseEntity.ok(adminService.getLowStockProducts());
	}

	@GetMapping("/revenue")
	public ResponseEntity<Double> getRevenue() {
		return ResponseEntity.ok(adminService.getTotalRevenue());
	}
}