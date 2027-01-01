package com.example.ecommerce.api;

import com.example.ecommerce.api.dto.ProductResponse;
import com.example.ecommerce.product.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	public Page<ProductResponse> search(
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return productService.search(q, page, size).map(ProductResponse::from);
	}

	@GetMapping("/{id}")
	public ProductResponse getById(@PathVariable Long id) {
		return ProductResponse.from(productService.getActiveById(id));
	}
}
