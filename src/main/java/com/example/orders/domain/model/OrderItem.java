package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;

import java.util.Objects;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Value Object (línea de la orden, parte del agregado {@link Order})
 * [PUEDE DEPENDER DE] Solo Java estándar y otras clases del dominio.
 *
 * <p>Una línea de pedido: qué producto, cuántas unidades y a qué precio. No tiene identidad
 * propia: solo existe dentro de una {@link Order}. Por eso es un Value Object inmutable.</p>
 *
 * <p>Reglas de negocio que garantiza (¡es imposible crear un ítem inválido!):</p>
 * <ul>
 *   <li>El producto debe tener id y nombre.</li>
 *   <li>La cantidad debe ser mayor que cero.</li>
 *   <li>El precio unitario debe ser mayor que cero.</li>
 * </ul>
 */
public record OrderItem(String productId, String productName, int quantity, Money unitPrice) {

    public OrderItem {
        if (productId == null || productId.isBlank()) {
            throw new DomainException("El ítem debe tener un id de producto");
        }
        if (productName == null || productName.isBlank()) {
            throw new DomainException("El ítem debe tener un nombre de producto");
        }
        if (quantity <= 0) {
            throw new DomainException("La cantidad debe ser mayor que cero (producto " + productId + ")");
        }
        Objects.requireNonNull(unitPrice, "El precio unitario no puede ser nulo");
        if (!unitPrice.isPositive()) {
            throw new DomainException("El precio unitario debe ser mayor que cero (producto " + productId + ")");
        }
    }

    /** Subtotal = precio unitario × cantidad. La lógica vive en el objeto que tiene los datos. */
    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
