package com.example.orders.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;

/**
 * [CAPA] Infraestructura
 * [ROL]  DTO de salida del adaptador REST (cada ítem de la respuesta)
 * [PUEDE DEPENDER DE] Java estándar.
 */
public record OrderItemResponse(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal) {
}
