package com.example.orders.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * [CAPA] Infraestructura
 * [ROL]  DTO de salida del adaptador REST (JSON de respuesta)
 * [PUEDE DEPENDER DE] Java estándar / Jackson.
 *
 * <p>¿Por qué no devolver el {@code Order} del dominio directamente? Porque el contrato de la API
 * (lo que ven tus clientes) y el modelo de negocio deben poder evolucionar por separado.
 * Renombrar un método del dominio no debería romper a los consumidores de la API.</p>
 */
public record OrderResponse(
        String id,
        String customerId,
        String status,
        List<OrderItemResponse> items,
        BigDecimal total,
        Instant createdAt) {
}
