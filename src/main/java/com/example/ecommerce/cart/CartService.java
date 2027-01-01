package com.example.ecommerce.cart;

import java.math.BigDecimal;
import java.util.List;

import com.example.ecommerce.api.dto.CartLineResponse;
import com.example.ecommerce.api.dto.CartResponse;
import com.example.ecommerce.common.ResourceNotFoundException;
import com.example.ecommerce.product.ProductEntity;
import com.example.ecommerce.product.ProductService;
import com.example.ecommerce.user.UserEntity;
import com.example.ecommerce.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

	private final CartItemRepository cartItems;
	private final UserRepository users;
	private final ProductService products;

	public CartService(CartItemRepository cartItems, UserRepository users, ProductService products) {
		this.cartItems = cartItems;
		this.users = users;
		this.products = products;
	}

	@Transactional(readOnly = true)
	public CartResponse getCart(String email) {
		UserEntity user = getUser(email);
		return toResponse(cartItems.findByUserIdOrderById(user.getId()));
	}

	@Transactional
	public CartResponse add(String email, Long productId, int quantity) {
		UserEntity user = getUser(email);
		ProductEntity product = products.getActiveById(productId);
		CartItemEntity item = cartItems.findByUserIdAndProductId(user.getId(), productId).orElse(null);
		int nextQuantity = quantity + (item == null ? 0 : item.getQuantity());
		if (nextQuantity > 100) {
			throw new IllegalStateException("A cart item cannot exceed 100 units");
		}
		if (nextQuantity > product.getInventoryQuantity()) {
			throw new IllegalStateException("Requested quantity exceeds available inventory");
		}
		if (item == null) {
			cartItems.save(new CartItemEntity(user, product, quantity));
		} else {
			item.setQuantity(nextQuantity);
		}
		return getCart(email);
	}

	@Transactional
	public CartResponse update(String email, Long productId, int quantity) {
		UserEntity user = getUser(email);
		CartItemEntity item = cartItems.findByUserIdAndProductId(user.getId(), productId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart item was not found"));
		ProductEntity product = products.getActiveById(productId);
		if (quantity > product.getInventoryQuantity()) {
			throw new IllegalStateException("Requested quantity exceeds available inventory");
		}
		item.setQuantity(quantity);
		return getCart(email);
	}

	@Transactional
	public void remove(String email, Long productId) {
		UserEntity user = getUser(email);
		if (cartItems.findByUserIdAndProductId(user.getId(), productId).isEmpty()) {
			throw new ResourceNotFoundException("Cart item was not found");
		}
		cartItems.deleteByUserIdAndProductId(user.getId(), productId);
	}

	private UserEntity getUser(String email) {
		return users.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User account was not found"));
	}

	private CartResponse toResponse(List<CartItemEntity> items) {
		List<CartLineResponse> lines = items.stream().map(CartLineResponse::from).toList();
		BigDecimal total = lines.stream().map(CartLineResponse::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return new CartResponse(lines, total);
	}
}
