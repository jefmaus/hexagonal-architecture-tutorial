package com.example.orders.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Value Object (identificador tipado)
 * [PUEDE DEPENDER DE] Solo Java estándar.
 *
 * <p>¿Por qué no usar un {@code UUID} directamente? Porque un {@code OrderId} no se puede
 * confundir con un id de cliente o de producto: el compilador te protege.
 * Además, la decisión "los ids son UUID" queda encapsulada aquí.</p>
 */
public record OrderId(UUID value) {

    public OrderId {
        Objects.requireNonNull(value, "El id de la orden no puede ser nulo");
    }

    /** Genera un id nuevo. El dominio decide su identidad, no la base de datos. */
    public static OrderId newId() {
        return new OrderId(UUID.randomUUID());
    }

    public static OrderId of(String value) {
        return new OrderId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
