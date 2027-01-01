package com.example.ecommerce.cart;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItemEntity, Long> {
	List<CartItemEntity> findByUserIdOrderById(Long userId);
	Optional<CartItemEntity> findByUserIdAndProductId(Long userId, Long productId);
	void deleteByUserIdAndProductId(Long userId, Long productId);
}
