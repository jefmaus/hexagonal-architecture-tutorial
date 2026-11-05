package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * [CAPA] Infraestructura
 * [ROL]  Modelo de persistencia (entidad JPA) del adaptador secundario
 * [PUEDE DEPENDER DE] JPA/Jakarta. NO la usa nadie fuera de este paquete.
 *
 * <p>⚠️ NO confundir con la entidad de dominio {@code Order}. Esta clase es el "molde de la tabla":
 * tiene setters, constructor vacío y anotaciones JPA porque Hibernate los necesita.
 * Si mañana cambiamos JPA por MongoDB, esta clase desaparece y el dominio ni se entera.</p>
 *
 * <p>El estado se guarda como {@code String} (no como el enum del dominio) para que la tabla
 * no dependa de cómo se llamen las constantes en Java.</p>
 */
@Entity
@Table(name = "orders")
public class OrderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Los ítems son Value Objects del agregado: se guardan como colección embebida. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_number")
    private List<OrderItemEmbeddable> items = new ArrayList<>();

    /** Requerido por JPA. */
    protected OrderJpaEntity() {
    }

    public OrderJpaEntity(UUID id, String customerId, String status, Instant createdAt, List<OrderItemEmbeddable> items) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
        this.items = new ArrayList<>(items);
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItemEmbeddable> getItems() {
        return items;
    }
}
