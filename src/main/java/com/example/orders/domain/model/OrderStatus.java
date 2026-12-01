package com.example.orders.domain.model;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Enum de dominio con reglas (máquina de estados)
 * [PUEDE DEPENDER DE] Nada.
 *
 * <pre>
 *   PENDING ──confirm()──▶ CONFIRMED
 *      │                       │
 *      │ cancel()              │ cancel()
 *      ▼                       ▼
 *   CANCELLED ◀────────────────┘
 * </pre>
 *
 * <p>Las transiciones permitidas son una REGLA DE NEGOCIO, así que viven aquí, en el dominio,
 * y no en el controller ni en el servicio.</p>
 */
public enum OrderStatus {

    /** Recién creada, esperando confirmación. Se puede confirmar o cancelar. */
    PENDING,
    /** Aceptada en firme pero aún no enviada: todavía se puede cancelar. */
    CONFIRMED,
    /** Cancelada: estado final, no admite más cambios. */
    CANCELLED;

    /**
     * Indica si la orden puede pasar del estado actual ({@code this}) al estado {@code target}.
     *
     * <p>No modifica nada: solo devuelve {@code true} o {@code false} según la máquina de estados del negocio.
     * Quien cambia el estado de verdad es {@code Order}, que consulta este método antes de asignar.</p>
     *
     * @param target estado al que se quiere pasar
     * @return {@code true} si la transición es válida, {@code false} en caso contrario
     */
    public boolean canTransitionTo(OrderStatus target) {
        return switch (this) {
            // Desde PENDING se puede confirmar la orden o cancelarla.
            case PENDING -> target == CONFIRMED || target == CANCELLED;
            // Desde CONFIRMED solo se puede cancelar (aún no se ha enviado).
            case CONFIRMED -> target == CANCELLED;
            // CANCELLED es un estado final: no admite ninguna transición.
            case CANCELLED -> false;
        };
    }
}
