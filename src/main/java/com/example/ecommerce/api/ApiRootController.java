package com.example.ecommerce.api;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiRootController {

	@GetMapping("/api")
	public Map<String, Object> info() {
		return Map.of(
			"service", "e-commerce-rest-api-java-spring",
			"status", "UP",
			"endpoints", Map.of(
				"health", "/actuator/health",
				"products", "/api/products",
				"register", "POST /api/auth/register",
				"login", "POST /api/auth/login"
			)
		);
	}
}
