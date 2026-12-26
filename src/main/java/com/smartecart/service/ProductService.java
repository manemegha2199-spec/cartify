package com.smartecart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.smartecart.dtos.ProductDTO;
import com.smartecart.dtos.ReviewRequest;
import com.smartecart.dtos.ReviewResponse;
import com.smartecart.entity.Category;
import com.smartecart.entity.OrderStatus;
import com.smartecart.entity.Product;
import com.smartecart.entity.Review;
import com.smartecart.entity.User;
import com.smartecart.repository.OrderRepository;
import com.smartecart.repository.ProductRepository;
import com.smartecart.repository.ReviewRepository;
import com.smartecart.repository.UserRepository;
import com.smartecart.util.DtoMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
	private final ProductRepository productRepository;
	private final ReviewRepository reviewRepository;
	private final UserRepository userRepository;
	private final OrderRepository orderRepository;
	private final DtoMapper dtoMapper; // ⭐ Inject mapper

	@Cacheable(value = "products", sync = true)
	public List<ProductDTO> getAllProducts() {
		return productRepository.findAll().stream().map(dtoMapper::toProductDTO).collect(Collectors.toList());
	}

	public ProductDTO getProductById(Long id) {
		Product p = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
		return dtoMapper.toProductDTO(p);
	}

	public List<ProductDTO> getProductsByCategory(Category category) {
		return productRepository.findByCategory(category).stream().map(dtoMapper::toProductDTO)
				.collect(Collectors.toList());
	}

	@CacheEvict(value = "products", allEntries = true)
	public ProductDTO addProduct(ProductDTO dto) {
		Product product = new Product();
		product.setName(dto.getName());
		product.setPrice(dto.getPrice());
		product.setQuantity(dto.getQuantity());
		product.setDescription(dto.getDescription());
		product.setCategory(dto.getCategory());

		if (dto.getImageUrl() == null || dto.getImageUrl().isEmpty()) {
			product.setImageUrl("https://via.placeholder.com/200");
		} else {
			product.setImageUrl(dto.getImageUrl());
		}

		return dtoMapper.toProductDTO(productRepository.save(product));
	}

	@CacheEvict(value = "products", allEntries = true)
	public ProductDTO updateProduct(Long id, ProductDTO dto) {
		Product p = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
		p.setName(dto.getName());
		p.setPrice(dto.getPrice());
		p.setQuantity(dto.getQuantity());
		p.setDescription(dto.getDescription());
		p.setCategory(dto.getCategory());
		p.setImageUrl(dto.getImageUrl());
		return dtoMapper.toProductDTO(productRepository.save(p));
	}

	@CacheEvict(value = "products", allEntries = true)
	public void deleteProduct(Long id) {
		productRepository.deleteById(id);
	}

	public List<ProductDTO> searchProducts(String keyword) {
		return productRepository.findByNameContainingIgnoreCase(keyword).stream().map(dtoMapper::toProductDTO)
				.collect(Collectors.toList());
	}

	// Add Review and Get Reviews remain unchanged...
	public ReviewResponse addReview(Long productId, String username, ReviewRequest req) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new RuntimeException("Product not found"));
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

		// 1. Prevent multiple reviews from the same user on the same product
		boolean alreadyReviewed = reviewRepository.findByProductId(productId).stream()
				.anyMatch(r -> r.getUser().getUsername().equals(username));
		if (alreadyReviewed) {
			throw new RuntimeException("You have already reviewed this product.");
		}

		// 2. ⭐ NEW: Verify the user has purchased and received this product
		boolean hasPurchasedAndDelivered = orderRepository.findByUserId(user.getId()).stream()
				// Only look at orders that have actually been delivered
				.filter(order -> order.getStatus() == OrderStatus.DELIVERED)
				// Flatten the order items into a single stream
				.flatMap(order -> order.getItems().stream())
				// Check if any of those items match the product they are trying to review
				.anyMatch(item -> item.getProduct().getId().equals(productId));

		// Block the review if they haven't bought it or it hasn't arrived yet
		if (!hasPurchasedAndDelivered) {
			throw new RuntimeException("You can only review products that you have purchased and received.");
		}

		// 3. Save the review
		Review review = new Review();
		review.setProduct(product);
		review.setUser(user);
		review.setRating(req.getRating());
		review.setComment(req.getComment());
		review.setCreatedAt(LocalDateTime.now());
		Review saved = reviewRepository.save(review);

		return mapToReviewResponse(saved);
	}

	public List<ReviewResponse> getReviews(Long productId) {
		return reviewRepository.findByProductId(productId).stream().map(this::mapToReviewResponse)
				.collect(Collectors.toList());
	}

	private ReviewResponse mapToReviewResponse(Review review) {
		ReviewResponse res = new ReviewResponse();
		res.setId(review.getId());
		res.setUsername(review.getUser().getUsername());
		res.setRating(review.getRating());
		res.setComment(review.getComment());
		res.setCreatedAt(review.getCreatedAt());
		return res;
	}
}