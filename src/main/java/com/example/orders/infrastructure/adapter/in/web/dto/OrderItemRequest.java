package com.example.orders.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * [CAPA] Infraestructura
 * [ROL]  DTO de entrada del adaptador REST (cada ítem del JSON)
 * [PUEDE DEPENDER DE] Jakarta Validation.
 */
public record OrderItemRequest(
        @NotBlank String productId,
        @NotBlank String productName,
        @NotNull @Positive Integer quantity,
        @NotNull @Positive BigDecimal unitPrice) {
}
