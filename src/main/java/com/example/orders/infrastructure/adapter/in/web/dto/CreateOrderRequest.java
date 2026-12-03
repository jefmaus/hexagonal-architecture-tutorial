package com.example.orders.infrastructure.adapter.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * [CAPA] Infraestructura
 * [ROL]  DTO de entrada del adaptador REST (cuerpo JSON de {@code POST /api/orders})
 * [PUEDE DEPENDER DE] Jakarta Validation, Jackson. Nunca llega al núcleo.
 *
 * <p>Validación de FORMATO (¿viene el campo? ¿es positivo?) → aquí, con anotaciones.
 * Validación de NEGOCIO (¿se puede confirmar?) → en el dominio.
 * Las dos conviven: el DTO protege la puerta, el dominio protege las reglas.</p>
 */
public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotEmpty List<@Valid OrderItemRequest> items) {
}
