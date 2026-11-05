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

    public boolean canTransitionTo(OrderStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == CANCELLED;
            case CONFIRMED -> target == CANCELLED;
            case CANCELLED -> false;
        };
    }
}
