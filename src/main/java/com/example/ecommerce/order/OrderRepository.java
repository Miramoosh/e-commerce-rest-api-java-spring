package com.example.ecommerce.order;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
	List<OrderEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
	List<OrderEntity> findAllByOrderByCreatedAtDesc();
	Optional<OrderEntity> findByIdAndUserId(Long id, Long userId);
}
