package com.example.ecommerce.api.dto;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, String role) {
}
