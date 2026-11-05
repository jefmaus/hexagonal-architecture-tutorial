package com.example.orders.domain.exception;

import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderStatus;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Excepción de dominio
 * [PUEDE DEPENDER DE] Clases del dominio.
 *
 * <p>Transición de estado no permitida, p. ej. confirmar una orden ya cancelada.
 * El adaptador web la traduce a {@code 409 Conflict}.</p>
 */
public class InvalidOrderStateException extends DomainException {

    private final OrderId orderId;
    private final OrderStatus currentStatus;
    private final OrderStatus targetStatus;

    public InvalidOrderStateException(OrderId orderId, OrderStatus currentStatus, OrderStatus targetStatus) {
        super("La orden %s no puede pasar de %s a %s".formatted(orderId, currentStatus, targetStatus));
        this.orderId = orderId;
        this.currentStatus = currentStatus;
        this.targetStatus = targetStatus;
    }

    public OrderId orderId() {
        return orderId;
    }

    public OrderStatus currentStatus() {
        return currentStatus;
    }

    public OrderStatus targetStatus() {
        return targetStatus;
    }
}
