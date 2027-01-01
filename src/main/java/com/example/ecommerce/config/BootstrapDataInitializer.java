package com.example.ecommerce.config;

import java.math.BigDecimal;
import java.util.List;

import com.example.ecommerce.product.ProductEntity;
import com.example.ecommerce.product.ProductRepository;
import com.example.ecommerce.user.Role;
import com.example.ecommerce.user.UserEntity;
import com.example.ecommerce.user.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapDataInitializer {

	@Bean
	CommandLineRunner initializeData(
			UserRepository users,
			ProductRepository products,
			PasswordEncoder passwordEncoder,
			@Value("${app.bootstrap-admin.email:}") String adminEmail,
			@Value("${app.bootstrap-admin.password:}") String adminPassword,
			@Value("${app.seed-demo-products:true}") boolean seedDemoProducts) {
		return args -> {
			if (!adminEmail.isBlank() && !adminPassword.isBlank()) {
				String normalizedEmail = adminEmail.trim().toLowerCase(java.util.Locale.ROOT);
				if (!users.existsByEmail(normalizedEmail)) {
					users.save(new UserEntity(normalizedEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
				}
			}

			if (seedDemoProducts && products.count() == 0) {
				products.saveAll(List.of(
					new ProductEntity("AUDIO-100", "Wireless Headphones",
						"Comfortable over-ear headphones with a long-lasting battery.", new BigDecimal("89.99"), 24),
					new ProductEntity("DESK-210", "Mechanical Keyboard",
						"A compact mechanical keyboard for work and everyday use.", new BigDecimal("74.50"), 18),
					new ProductEntity("BAG-320", "Everyday Backpack",
						"A durable backpack with a padded laptop compartment.", new BigDecimal("59.00"), 32)));
			}
		};
	}
}
