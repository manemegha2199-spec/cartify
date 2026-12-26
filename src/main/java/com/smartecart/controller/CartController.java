package com.smartecart.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.smartecart.dtos.CartRequest;
import com.smartecart.service.CartService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

	private final CartService cartService;

	@PostMapping
	public ResponseEntity<?> addCart(@AuthenticationPrincipal UserDetails user, @RequestBody CartRequest request) {
		return ResponseEntity.ok(cartService.addToCart(user.getUsername(), request));
	}

	@GetMapping
	public ResponseEntity<?> getCart(@AuthenticationPrincipal UserDetails user) {
		return ResponseEntity.ok(cartService.getCartResponse(user.getUsername()));
	}

	// ⭐ NEW: PUT mapping for adjusting quantity
	@PutMapping("/{productId}")
	public ResponseEntity<?> updateCartQuantity(@AuthenticationPrincipal UserDetails user, @PathVariable Long productId,
			@RequestParam int quantity) {
		return ResponseEntity.ok(cartService.updateItemQuantity(user.getUsername(), productId, quantity));
	}

	// ⭐ NEW: DELETE mapping for removing an item
	@DeleteMapping("/{productId}")
	public ResponseEntity<?> removeCartItem(@AuthenticationPrincipal UserDetails user, @PathVariable Long productId) {
		return ResponseEntity.ok(cartService.removeCartItem(user.getUsername(), productId));
	}
}