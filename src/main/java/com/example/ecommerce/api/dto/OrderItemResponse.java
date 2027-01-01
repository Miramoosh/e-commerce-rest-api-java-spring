package com.example.ecommerce.api.dto;

import java.math.BigDecimal;

import com.example.ecommerce.order.OrderItemEntity;

public record OrderItemResponse(
		Long productId,
		String productSku,
		String productName,
		BigDecimal unitPrice,
		int quantity,
		BigDecimal lineTotal) {
	public static OrderItemResponse from(OrderItemEntity item) {
		return new OrderItemResponse(item.getProductId(), item.getProductSku(), item.getProductName(),
				item.getUnitPrice(), item.getQuantity(), item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
	}
}
