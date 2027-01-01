package com.example.ecommerce.product;

import com.example.ecommerce.api.dto.ProductRequest;
import com.example.ecommerce.common.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository products;

	public ProductService(ProductRepository products) {
		this.products = products;
	}

	@Transactional(readOnly = true)
	public Page<ProductEntity> search(String query, int page, int size) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.clamp(size, 1, 100);
		String normalizedQuery = query == null || query.isBlank() ? null : query.trim();
		return products.searchActive(normalizedQuery, PageRequest.of(safePage, safeSize, Sort.by("name").ascending()));
	}

	@Transactional(readOnly = true)
	public ProductEntity getActiveById(Long id) {
		ProductEntity product = products.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product " + id + " was not found"));
		if (!product.isActive()) {
			throw new ResourceNotFoundException("Product " + id + " was not found");
		}
		return product;
	}

	@Transactional
	public ProductEntity create(ProductRequest request) {
		return products.save(new ProductEntity(normalizeSku(request.sku()), request.name().trim(),
				request.description().trim(), request.price(), request.inventoryQuantity()));
	}

	@Transactional
	public ProductEntity update(Long id, ProductRequest request) {
		ProductEntity product = products.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product " + id + " was not found"));
		product.update(normalizeSku(request.sku()), request.name().trim(), request.description().trim(),
				request.price(), request.inventoryQuantity());
		return product;
	}

	@Transactional
	public void deactivate(Long id) {
		ProductEntity product = products.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product " + id + " was not found"));
		product.deactivate();
	}

	private String normalizeSku(String sku) {
		return sku.trim().toUpperCase(java.util.Locale.ROOT);
	}
}
