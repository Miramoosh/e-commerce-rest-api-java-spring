package com.example.ecommerce.api;

import java.util.List;

import com.example.ecommerce.api.dto.CheckoutRequest;
import com.example.ecommerce.api.dto.OrderResponse;
import com.example.ecommerce.order.OrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse checkout(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckoutRequest request) {
		return orderService.checkout(jwt.getSubject(), request);
	}

	@GetMapping
	public List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt, Authentication authentication) {
		return orderService.list(jwt.getSubject(), authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
	}

	@GetMapping("/{id}")
	public OrderResponse getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt, Authentication authentication) {
		boolean admin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
		return orderService.getById(id, jwt.getSubject(), admin);
	}
}
