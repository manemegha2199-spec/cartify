package com.smartecart.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.smartecart.dtos.CartRequest;
import com.smartecart.dtos.CartResponse;
import com.smartecart.entity.CartItem;
import com.smartecart.entity.Product;
import com.smartecart.entity.User;
import com.smartecart.exception.ProductOutOfStockException;
import com.smartecart.repository.ProductRepository;
import com.smartecart.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

	private final UserRepository userRepository;
	private final ProductRepository productRepository;
	private final CartDataManager cartDataManager;

	@Transactional
	public CartResponse addToCart(String username, CartRequest request) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new RuntimeException("Product not found"));

		int existingQuantity = cartDataManager.getCartItems(user).stream()
				.filter(item -> item.getProduct().getId().equals(product.getId())).mapToInt(CartItem::getQuantity)
				.findFirst().orElse(0);

		if (product.getQuantity() < (existingQuantity + request.getQuantity())) {
			throw new ProductOutOfStockException("Cannot add to cart. Only " + product.getQuantity() + " in stock.");
		}

		cartDataManager.saveOrUpdateCartItem(user, product, request.getQuantity());
		return getCartResponse(username);
	}

	// ⭐ NEW: Updates exact quantity (for the + / - buttons)
	@Transactional
	public CartResponse updateItemQuantity(String username, Long productId, int newQuantity) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));

		if (newQuantity <= 0) {
			return removeCartItem(username, productId); // If they hit '-', and it goes to 0, just remove it.
		}

		if (product.getQuantity() < newQuantity) {
			throw new ProductOutOfStockException("Cannot update. Only " + product.getQuantity() + " in stock.");
		}

		cartDataManager.setExactCartItemQuantity(user, product, newQuantity);
		return getCartResponse(username);
	}

	// ⭐ NEW: Removes a specific item
	@Transactional
	public CartResponse removeCartItem(String username, Long productId) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));

		cartDataManager.removeSpecificCartItem(user, product);
		return getCartResponse(username);
	}

	public CartResponse getCartResponse(String username) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		List<CartItem> items = cartDataManager.getCartItems(user);
		return mapToResponse(items, username);
	}

	private CartResponse mapToResponse(List<CartItem> items, String username) {
		List<CartResponse.CartItemDTO> itemDTOs = new ArrayList<>();
		double total = 0;

		for (CartItem item : items) {
			double subTotal = item.getProduct().getPrice() * item.getQuantity();
			itemDTOs.add(new CartResponse.CartItemDTO(item.getProduct().getId(), item.getProduct().getName(),
					item.getQuantity(), item.getProduct().getPrice(), subTotal));
			total += subTotal;
		}
		return new CartResponse(username, itemDTOs, total);
	}
}