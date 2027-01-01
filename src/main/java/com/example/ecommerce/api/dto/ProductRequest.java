package com.example.ecommerce.api.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
		@NotBlank @Size(max = 64) String sku,
		@NotBlank @Size(max = 160) String name,
		@NotBlank @Size(max = 4000) String description,
		@NotNull @DecimalMin(value = "0.01") BigDecimal price,
		@PositiveOrZero int inventoryQuantity) {
}
