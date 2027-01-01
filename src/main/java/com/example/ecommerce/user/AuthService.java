package com.example.ecommerce.user;

import java.util.Locale;

import com.example.ecommerce.common.ConflictException;
import com.example.ecommerce.api.dto.AuthResponse;
import com.example.ecommerce.api.dto.LoginRequest;
import com.example.ecommerce.api.dto.RegisterRequest;
import com.example.ecommerce.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtService jwtService) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = normalize(request.email());
		if (users.existsByEmail(email)) {
			throw new ConflictException("An account with this email already exists");
		}
		UserEntity user = users.save(new UserEntity(email, passwordEncoder.encode(request.password()), Role.CUSTOMER));
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(user.getEmail(), request.password()));
		return tokenResponse(authentication, user.getRole());
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(normalize(request.email()), request.password()));
		UserEntity user = users.findByEmail(authentication.getName())
				.orElseThrow(() -> new IllegalStateException("Authenticated user record is missing"));
		return tokenResponse(authentication, user.getRole());
	}

	private AuthResponse tokenResponse(Authentication authentication, Role role) {
		JwtService.IssuedToken token = jwtService.issue(authentication);
		return new AuthResponse(token.value(), "Bearer", token.expiresAt(), role.name());
	}

	public static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
