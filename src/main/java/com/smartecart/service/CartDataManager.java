package com.smartecart.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.smartecart.entity.CartItem;
import com.smartecart.entity.Product;
import com.smartecart.entity.RedisCart;
import com.smartecart.entity.User;
import com.smartecart.repository.CartRepository;
import com.smartecart.repository.ProductRepository;
import com.smartecart.repository.RedisCartRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class CartDataManager {

	private final CartRepository cartRepository;
	private final RedisCartRepository redisCartRepository;
	private final ProductRepository productRepository;

	@Value("${cart.redis.enabled:false}")
	private boolean isRedisEnabled;

	public List<CartItem> getCartItems(User user) {
		if (isRedisEnabled) {
			try {
				RedisCart redisCart = redisCartRepository.findById(user.getUsername()).orElse(null);
				if (redisCart != null && redisCart.getProducts() != null && !redisCart.getProducts().isEmpty()) {
					return mapRedisToCartItems(redisCart, user);
				}

				List<CartItem> dbItems = cartRepository.findByUser(user);
				if (!dbItems.isEmpty()) {
					saveToRedisCache(user.getUsername(), dbItems);
				}
				return dbItems;
			} catch (Exception e) {
				log.error("Redis unreachable, falling back to database", e);
				return cartRepository.findByUser(user);
			}
		}
		return cartRepository.findByUser(user);
	}

	public void saveOrUpdateCartItem(User user, Product product, int quantity) {
		CartItem item = cartRepository.findByUserAndProduct(user, product).orElse(new CartItem());
		item.setUser(user);
		item.setProduct(product);
		item.setQuantity(item.getId() == null ? quantity : item.getQuantity() + quantity);
		cartRepository.save(item);

		if (isRedisEnabled) {
			updateRedisItem(user.getUsername(), product.getId(), item.getQuantity());
		}
	}

	// ⭐ NEW: Overrides the quantity exactly instead of adding to it
	public void setExactCartItemQuantity(User user, Product product, int exactQuantity) {
		CartItem item = cartRepository.findByUserAndProduct(user, product).orElse(new CartItem());
		item.setUser(user);
		item.setProduct(product);
		item.setQuantity(exactQuantity);
		cartRepository.save(item);

		if (isRedisEnabled) {
			updateRedisItem(user.getUsername(), product.getId(), exactQuantity);
		}
	}

	// ⭐ NEW: Removes a single item entirely
	public void removeSpecificCartItem(User user, Product product) {
		cartRepository.findByUserAndProduct(user, product).ifPresent(cartRepository::delete);

		if (isRedisEnabled) {
			try {
				redisCartRepository.findById(user.getUsername()).ifPresent(cart -> {
					if (cart.getProducts() != null) {
						cart.getProducts().remove(product.getId());
						if (cart.getProducts().isEmpty()) {
							redisCartRepository.deleteById(user.getUsername());
						} else {
							redisCartRepository.save(cart);
						}
					}
				});
			} catch (Exception e) {
				log.error("Failed to update Redis cache", e);
			}
		}
	}

	public void clearCart(User user) {
		List<CartItem> items = cartRepository.findByUser(user);
		cartRepository.deleteAll(items);

		if (isRedisEnabled) {
			try {
				redisCartRepository.deleteById(user.getUsername());
			} catch (Exception e) {
				log.error("Failed to clear Redis cache", e);
			}
		}
	}

	private void updateRedisItem(String username, Long productId, int qty) {
		try {
			RedisCart cart = redisCartRepository.findById(username).orElse(new RedisCart());
			cart.setUserId(username);
			Map<Long, Integer> products = cart.getProducts() != null ? cart.getProducts() : new HashMap<>();
			products.put(productId, qty);
			cart.setProducts(products);
			redisCartRepository.save(cart);
		} catch (Exception e) {
			log.error("Failed to update Redis cache", e);
		}
	}

	private List<CartItem> mapRedisToCartItems(RedisCart redisCart, User user) {
		List<CartItem> items = new ArrayList<>();
		for (Map.Entry<Long, Integer> entry : redisCart.getProducts().entrySet()) {
			Product product = productRepository.findById(entry.getKey()).orElse(null);
			if (product != null) {
				CartItem item = new CartItem();
				item.setUser(user);
				item.setProduct(product);
				item.setQuantity(entry.getValue());
				items.add(item);
			}
		}
		return items;
	}

	private void saveToRedisCache(String username, List<CartItem> dbItems) {
		try {
			RedisCart redisCart = new RedisCart();
			redisCart.setUserId(username);
			Map<Long, Integer> products = new HashMap<>();
			for (CartItem item : dbItems) {
				products.put(item.getProduct().getId(), item.getQuantity());
			}
			redisCart.setProducts(products);
			redisCartRepository.save(redisCart);
		} catch (Exception e) {
			log.error("Failed to sync DB items to Redis", e);
		}
	}
}