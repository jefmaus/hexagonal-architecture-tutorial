package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/**
 * [CAPA] Infraestructura
 * [ROL]  Modelo de persistencia (fila de la tabla {@code order_items})
 * [PUEDE DEPENDER DE] JPA/Jakarta.
 *
 * <p>Equivalente "de base de datos" del Value Object de dominio {@code OrderItem}.
 * La traducción entre ambos la hace {@link OrderJpaMapper}.</p>
 */
@Embeddable
public class OrderItemEmbeddable {

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    /** Requerido por JPA. */
    protected OrderItemEmbeddable() {
    }

    public OrderItemEmbeddable(String productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
