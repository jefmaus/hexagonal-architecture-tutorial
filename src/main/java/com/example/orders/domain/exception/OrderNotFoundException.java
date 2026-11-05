package com.example.orders.domain.exception;

import com.example.orders.domain.model.OrderId;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Excepción de dominio
 * [PUEDE DEPENDER DE] Clases del dominio.
 *
 * <p>La orden pedida no existe. La lanzan los casos de uso cuando el puerto de salida
 * devuelve vacío. El adaptador web la traduce a {@code 404 Not Found}.</p>
 */
public class OrderNotFoundException extends DomainException {

    private final OrderId orderId;

    public OrderNotFoundException(OrderId orderId) {
        super("No existe la orden " + orderId);
        this.orderId = orderId;
    }

    public OrderId orderId() {
        return orderId;
    }
}
