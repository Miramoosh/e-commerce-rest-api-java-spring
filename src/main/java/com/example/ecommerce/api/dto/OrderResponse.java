package com.example.ecommerce.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.ecommerce.order.OrderEntity;
import com.example.ecommerce.order.OrderStatus;

public record OrderResponse(
		Long id,
		String customerEmail,
		OrderStatus status,
		BigDecimal total,
		String shippingAddress,
		Instant createdAt,
		List<OrderItemResponse> items) {
	public static OrderResponse from(OrderEntity order) {
		return new OrderResponse(order.getId(), order.getUser().getEmail(), order.getStatus(), order.getTotal(),
				order.getShippingAddress(), order.getCreatedAt(),
				order.getItems().stream().map(OrderItemResponse::from).toList());
	}
}
