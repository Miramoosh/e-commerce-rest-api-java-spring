package com.example.ecommerce.security;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final Duration expiration;

	public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration:PT1H}") Duration expiration) {
		this.jwtEncoder = jwtEncoder;
		this.expiration = expiration;
	}

	public IssuedToken issue(Authentication authentication) {
		Instant now = Instant.now();
		Instant expiresAt = now.plus(expiration);
		List<String> roles = authentication.getAuthorities().stream()
			.map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
			.toList();
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuer("ecommerce-api")
			.issuedAt(now)
			.expiresAt(expiresAt)
			.subject(authentication.getName())
			.claim("roles", roles)
			.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new IssuedToken(token, expiresAt);
	}

	public record IssuedToken(String value, Instant expiresAt) {
	}
}
