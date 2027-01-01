package com.example.ecommerce.api.dto;

import com.example.ecommerce.order.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {
}
