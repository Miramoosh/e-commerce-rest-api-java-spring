package com.example.ecommerce.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import com.example.ecommerce.api.dto.CheckoutRequest;
import com.example.ecommerce.api.dto.OrderResponse;
import com.example.ecommerce.common.ConflictException;
import com.example.ecommerce.common.ResourceNotFoundException;
import com.example.ecommerce.cart.CartItemEntity;
import com.example.ecommerce.cart.CartItemRepository;
import com.example.ecommerce.product.ProductRepository;
import com.example.ecommerce.user.UserEntity;
import com.example.ecommerce.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final CartItemRepository cartItems;
	private final UserRepository users;
	private final ProductRepository products;

	public OrderService(OrderRepository orders, CartItemRepository cartItems, UserRepository users,
			ProductRepository products) {
		this.orders = orders;
		this.cartItems = cartItems;
		this.users = users;
		this.products = products;
	}

	@Transactional
	public OrderResponse checkout(String email, CheckoutRequest request) {
		UserEntity user = getUser(email);
		List<CartItemEntity> items = cartItems.findByUserIdOrderById(user.getId());
		if (items.isEmpty()) {
			throw new ConflictException("Add at least one item to the cart before checking out");
		}
		for (CartItemEntity item : items) {
			if (!item.getProduct().isActive() || item.getQuantity() > item.getProduct().getInventoryQuantity()) {
				throw new ConflictException("Cart contains an unavailable or out-of-stock product");
			}
		}

		BigDecimal total = items.stream()
				.map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		OrderEntity order = new OrderEntity(user, total, request.shippingAddress().trim());
		for (CartItemEntity cartItem : items) {
			var product = cartItem.getProduct();
			product.reduceInventory(cartItem.getQuantity());
			order.addItem(new OrderItemEntity(product.getId(), product.getSku(), product.getName(),
					product.getPrice(), cartItem.getQuantity()));
		}
		OrderEntity savedOrder = orders.save(order);
		cartItems.deleteAll(items);
		return OrderResponse.from(savedOrder);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> list(String email, boolean admin) {
		if (admin) {
			return orders.findAllByOrderByCreatedAtDesc().stream().map(OrderResponse::from).toList();
		}
		UserEntity user = getUser(email);
		return orders.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(OrderResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public OrderResponse getById(Long id, String email, boolean admin) {
		if (admin) {
			return orders.findById(id)
					.map(OrderResponse::from)
					.orElseThrow(() -> new ResourceNotFoundException("Order " + id + " was not found"));
		}
		UserEntity user = getUser(email);
		return orders.findByIdAndUserId(id, user.getId())
				.map(OrderResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("Order " + id + " was not found"));
	}

	@Transactional
	public OrderResponse updateStatus(Long id, OrderStatus nextStatus) {
		OrderEntity order = orders.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Order " + id + " was not found"));
		if (!allowedTransitions(order.getStatus()).contains(nextStatus)) {
			throw new ConflictException("Order cannot move from " + order.getStatus() + " to " + nextStatus);
		}
		if (nextStatus == OrderStatus.CANCELLED) {
			for (OrderItemEntity item : order.getItems()) {
				products.findById(item.getProductId()).ifPresent(product -> product.increaseInventory(item.getQuantity()));
			}
		}
		order.setStatus(nextStatus);
		return OrderResponse.from(order);
	}

	private Set<OrderStatus> allowedTransitions(OrderStatus status) {
		return switch (status) {
			case PLACED -> Set.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED);
			case PROCESSING -> Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED);
			case SHIPPED -> Set.of(OrderStatus.DELIVERED);
			case DELIVERED, CANCELLED -> Set.of();
		};
	}

	private UserEntity getUser(String email) {
		return users.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User account was not found"));
	}
}
