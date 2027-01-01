package com.example.ecommerce.api.dto;

import java.math.BigDecimal;

import com.example.ecommerce.cart.CartItemEntity;

public record CartLineResponse(
		Long id,
		Long productId,
		String sku,
		String productName,
		BigDecimal unitPrice,
		int quantity,
		BigDecimal lineTotal) {
	public static CartLineResponse from(CartItemEntity item) {
		BigDecimal lineTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
		return new CartLineResponse(item.getId(), item.getProduct().getId(), item.getProduct().getSku(),
				item.getProduct().getName(), item.getProduct().getPrice(), item.getQuantity(), lineTotal);
	}
}
