package com.smartecart.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import com.smartecart.dtos.OrderItemDTO;
import com.smartecart.dtos.OrderResponse;
import com.smartecart.entity.*;
import com.smartecart.exception.ProductOutOfStockException;
import com.smartecart.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);
	private final ProductRepository productRepository;
	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final CartDataManager cartDataManager;
	private final InventoryReservationRepository reservationRepository;

	@Transactional
	@CacheEvict(value = "products", allEntries = true)
	public OrderResponse placeOrder(String username) {
		log.info("Starting order placement for user: {}", username);
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

		if (user.getAddress() == null || user.getAddress().trim().isEmpty() || user.getPhone() == null
				|| user.getPhone().trim().isEmpty()) {
			throw new RuntimeException(
					"Please update your Shipping Address and Phone Number in your Profile before checking out.");
		}

		List<CartItem> cartItems = cartDataManager.getCartItems(user);
		if (cartItems == null || cartItems.isEmpty()) {
			throw new RuntimeException("Cannot place order: Cart is empty");
		}

		Order order = new Order();
		order.setUserId(user.getId());
		order.setCreatedAt(LocalDateTime.now());
		order.setStatus(OrderStatus.CREATED);
		order.setShippingAddress(user.getAddress());
		order.setPhone(user.getPhone());

		List<OrderItem> orderItems = new ArrayList<>();
		double grandTotal = 0;

		for (CartItem cartItem : cartItems) {
			Product product = cartItem.getProduct();
			int quantity = cartItem.getQuantity();

			if (product.getQuantity() < quantity) {
				throw new ProductOutOfStockException("Insufficient stock for product: " + product.getName());
			}

			product.setQuantity(product.getQuantity() - quantity);
			productRepository.save(product);
			OrderItem orderItem = new OrderItem();
			orderItem.setProduct(product);
			orderItem.setQuantity(quantity);
			orderItem.setPrice(product.getPrice());
			orderItem.setOrder(order);
			orderItems.add(orderItem);

			grandTotal += (product.getPrice() * quantity);
		}

		order.setTotalAmount(grandTotal);
		order.setItems(orderItems);
		Order savedOrder = orderRepository.save(order);
		cartDataManager.clearCart(user);

		return mapToOrderResponse(savedOrder);
	}

	@Transactional
	@CacheEvict(value = "products", allEntries = true)
	public OrderResponse placeOrderFromReservations(String username, List<Long> reservationIds) {
		log.info("Starting order placement from reservations for user: {}", username);
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));

		if (user.getAddress() == null || user.getAddress().trim().isEmpty() || user.getPhone() == null
				|| user.getPhone().trim().isEmpty()) {
			throw new RuntimeException(
					"Please update your Shipping Address and Phone Number in your Profile before checking out.");
		}

		List<InventoryReservation> reservations = reservationRepository.findAllById(reservationIds);
		if (reservations.isEmpty()) {
			throw new RuntimeException("No valid reservations found.");
		}

		Order order = new Order();
		order.setUserId(user.getId());
		order.setCreatedAt(LocalDateTime.now());
		order.setStatus(OrderStatus.CREATED);
		order.setShippingAddress(user.getAddress());
		order.setPhone(user.getPhone());

		List<OrderItem> orderItems = new ArrayList<>();
		double grandTotal = 0;

		for (InventoryReservation res : reservations) {
			if (res.getStatus() != ReservationStatus.RESERVED || res.getExpiryTime().isBefore(LocalDateTime.now())) {
				throw new RuntimeException("Reservation expired or invalid: " + res.getId());
			}

			Product product = res.getProduct();
			OrderItem orderItem = new OrderItem();
			orderItem.setProduct(product);
			orderItem.setQuantity(res.getQuantity());
			orderItem.setPrice(product.getPrice());
			orderItem.setOrder(order);
			orderItems.add(orderItem);

			grandTotal += (product.getPrice() * res.getQuantity());

			res.setStatus(ReservationStatus.CONFIRMED);
			reservationRepository.save(res);
		}

		order.setTotalAmount(grandTotal);
		order.setItems(orderItems);
		Order savedOrder = orderRepository.save(order);

		cartDataManager.clearCart(user);

		return mapToOrderResponse(savedOrder);
	}

	@Transactional
	@CacheEvict(value = "products", allEntries = true)
	public OrderResponse cancelMyOrder(String username, Long orderId) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));

		if (!order.getUserId().equals(user.getId())) {
			throw new RuntimeException("You do not have permission to cancel this order.");
		}

		if (order.getStatus() != OrderStatus.CREATED) {
			throw new RuntimeException("Order cannot be cancelled because it is already " + order.getStatus());
		}

		order.setStatus(OrderStatus.CANCELLED);

		for (OrderItem item : order.getItems()) {
			Product product = item.getProduct();
			product.setQuantity(product.getQuantity() + item.getQuantity());
			productRepository.save(product);
		}

		return mapToOrderResponse(orderRepository.save(order));
	}

	public List<OrderResponse> getOrders(String username) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		List<Order> orders = orderRepository.findByUserId(user.getId());

		List<OrderResponse> responses = new ArrayList<>();
		for (Order order : orders) {
			responses.add(mapToOrderResponse(order));
		}
		return responses;
	}

	private OrderResponse mapToOrderResponse(Order order) {
		OrderResponse res = new OrderResponse();
		res.setOrderId(order.getId());
		res.setUserId(order.getUserId()); // ⭐ ADDED
		res.setTotalAmount(order.getTotalAmount());
		res.setStatus(order.getStatus().name());
		res.setCreatedAt(order.getCreatedAt());
		res.setShippingAddress(order.getShippingAddress());
		res.setPhone(order.getPhone());

		List<OrderItemDTO> itemDTOs = new ArrayList<>();
		for (OrderItem item : order.getItems()) {
			OrderItemDTO itemDTO = new OrderItemDTO();
			itemDTO.setProductName(item.getProduct().getName());
			itemDTO.setQuantity(item.getQuantity());
			itemDTO.setUnitPrice(item.getPrice());
			itemDTOs.add(itemDTO);
		}
		res.setItems(itemDTOs);
		return res;
	}

	public double getTotalRevenue() {
		Double revenue = orderRepository.getTotalRevenue();
		return revenue != null ? revenue : 0;
	}
}