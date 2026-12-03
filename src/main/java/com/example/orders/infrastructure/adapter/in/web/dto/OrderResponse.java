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
 *
 * <p>¿Por qué está en {@code adapter.in} si es una salida? Porque pertenece al adaptador PRIMARIO REST,
 * el mismo que recibe {@link CreateOrderRequest}: {@code in}/{@code out} indica quién inicia la llamada
 * (el cliente HTTP llama al núcleo), no hacia dónde van los datos.</p>
 */
public record OrderResponse(
        String id,
        String customerId,
        String status,
        List<OrderItemResponse> items,
        BigDecimal total,
        Instant createdAt) {
}
