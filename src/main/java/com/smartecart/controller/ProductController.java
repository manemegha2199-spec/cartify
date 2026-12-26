package com.smartecart.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.smartecart.dtos.ProductDTO;
import com.smartecart.dtos.ReviewRequest;
import com.smartecart.entity.Category;
import com.smartecart.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public ResponseEntity<List<ProductDTO>> getProducts() {
		return ResponseEntity.ok(productService.getAllProducts());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
		return ResponseEntity.ok(productService.getProductById(id));
	}

	@GetMapping("/category/{category}")
	public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Category category) {
		return ResponseEntity.ok(productService.getProductsByCategory(category));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO productDto) {
		return ResponseEntity.status(201).body(productService.addProduct(productDto));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductDTO> update(@PathVariable Long id, @Valid @RequestBody ProductDTO productDto) {
		return ResponseEntity.ok(productService.updateProduct(id, productDto));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		productService.deleteProduct(id);
		return ResponseEntity.ok("Product deleted successfully");
	}

	@GetMapping("/search")
	public ResponseEntity<List<ProductDTO>> search(@RequestParam String keyword) {
		return ResponseEntity.ok(productService.searchProducts(keyword));
	}

	// Reviews remain unchanged (they are already fine!)
	@PostMapping("/{id}/reviews")
	public ResponseEntity<?> addReview(@PathVariable Long id, @AuthenticationPrincipal UserDetails user,
			@RequestBody ReviewRequest req) {
		return ResponseEntity.ok(productService.addReview(id, user.getUsername(), req));
	}

	@GetMapping("/{id}/reviews")
	public ResponseEntity<?> getReviews(@PathVariable Long id) {
		return ResponseEntity.ok(productService.getReviews(id));
	}
}