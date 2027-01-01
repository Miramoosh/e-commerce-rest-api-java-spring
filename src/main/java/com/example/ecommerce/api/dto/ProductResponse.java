package com.example.ecommerce.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.ecommerce.product.ProductEntity;

public record ProductResponse(
		Long id,
		String sku,
		String name,
		String description,
		BigDecimal price,
		int inventoryQuantity,
		Instant createdAt) {
	public static ProductResponse from(ProductEntity product) {
		return new ProductResponse(product.getId(), product.getSku(), product.getName(), product.getDescription(),
				product.getPrice(), product.getInventoryQuantity(), product.getCreatedAt());
	}
}
