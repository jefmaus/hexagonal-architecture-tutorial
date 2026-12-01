package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.exception.InvalidOrderStateException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Entidad · Raíz de Agregado (Aggregate Root)
 * [PUEDE DEPENDER DE] Solo Java estándar y otras clases del dominio.
 *
 * <p>El corazón del ejemplo. Una orden agrupa sus ítems (Value Objects) y protege sus reglas:
 * nadie puede dejarla en un estado inválido porque TODO cambio pasa por sus métodos.
 * Fíjate en lo que NO hay aquí: ni {@code @Entity}, ni {@code @Table}, ni {@code @Service}.
 * Esta clase no sabe si se guarda en H2, PostgreSQL, Mongo o en un archivo.</p>
 *
 * <p>Dos formas de obtener una {@code Order}:</p>
 * <ul>
 *   <li>{@link #create}: una orden NUEVA. Aplica todas las reglas de creación.</li>
 *   <li>{@link #restore}: RECONSTRUIR una orden que ya existía (la usa el adaptador de persistencia).</li>
 * </ul>
 *
 * <p>Es una <b>Entidad</b>: tiene identidad ({@link OrderId}). Dos órdenes con los mismos datos
 * pero distinto id son órdenes distintas; por eso {@code equals} compara solo el id.</p>
 */
public class Order {

    private final OrderId id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Instant createdAt;
    private OrderStatus status;

    private Order(OrderId id, String customerId, List<OrderItem> items, OrderStatus status, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    /**
     * Fábrica para una orden NUEVA.
     * Regla de negocio: debe tener cliente y al menos un ítem. Siempre nace en {@link OrderStatus#PENDING}.
     *
     * <p>La fecha de creación la RECIBE (no llama a {@code Instant.now()}): así el dominio no depende
     * del reloj del sistema y los tests pueden fijar la hora que quieran.</p>
     */
    public static Order create(String customerId, List<OrderItem> items, Instant createdAt) {
        if (customerId == null || customerId.isBlank()) {
            throw new DomainException("La orden debe tener un cliente");
        }
        if (items == null || items.isEmpty()) {
            throw new DomainException("La orden debe tener al menos un ítem");
        }
        return new Order(OrderId.newId(), customerId, items, OrderStatus.PENDING, createdAt);
    }

    /**
     * Reconstruye una orden existente (p. ej. leída de la base de datos).
     * No aplica reglas de creación: la orden ya pasó por ellas cuando se creó.
     */
    public static Order restore(OrderId id, String customerId, List<OrderItem> items,
                                OrderStatus status, Instant createdAt) {
        return new Order(id, customerId, items, status, createdAt);
    }

    // ─────────────────────────── Comportamiento (reglas de negocio) ───────────────────────────

    /** Confirma la orden. Solo es posible si está PENDING. */
    public void confirm() {
        changeStatusTo(OrderStatus.CONFIRMED);
    }

    /** Cancela la orden. Posible si está PENDING o CONFIRMED; una cancelada no se puede volver a cancelar. */
    public void cancel() {
        changeStatusTo(OrderStatus.CANCELLED);
    }

    /** El total lo calcula la propia orden: nadie de fuera debe "recalcularlo" a mano. */
    public Money total() {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.ZERO, Money::add);
    }

    private void changeStatusTo(OrderStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidOrderStateException(id, status, target);
        }
        this.status = target;
    }

    // ─────────────────────────── Lectura (sin setters públicos) ───────────────────────────

    public OrderId id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    /** Lista inmutable: nadie puede añadir ítems "por la puerta de atrás". */
    public List<OrderItem> items() {
        return items;
    }

    public OrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Order other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Order[id=%s, customer=%s, status=%s, total=%s]".formatted(id, customerId, status, total());
    }
}
