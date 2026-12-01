package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.exception.InvalidOrderStateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests del DOMINIO: JUnit puro. Sin Spring, sin base de datos, sin mocks.
 * Se ejecutan en milisegundos porque el dominio no depende de nada.
 * Si tus reglas de negocio no se pueden probar así, probablemente están en la capa equivocada.
 */
class OrderTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final OrderItem KEYBOARD = new OrderItem("SKU-1", "Teclado", 2, Money.of("10.00"));
    private static final OrderItem MONITOR = new OrderItem("SKU-2", "Monitor", 1, Money.of("150.50"));

    @Test
    @DisplayName("Una orden nueva nace PENDING y calcula su total")
    void newOrderIsPendingAndCalculatesTotal() {
        Order order = Order.create("customer-1", List.of(KEYBOARD, MONITOR), NOW);

        assertThat(order.id()).isNotNull();
        assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.total()).isEqualTo(Money.of("170.50"));
        assertThat(order.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("No se puede crear una orden sin ítems")
    void cannotCreateOrderWithoutItems() {
        assertThatThrownBy(() -> Order.create("customer-1", List.of(), NOW))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("al menos un ítem");
    }

    @Test
    @DisplayName("No se puede crear una orden sin cliente")
    void cannotCreateOrderWithoutCustomer() {
        assertThatThrownBy(() -> Order.create(" ", List.of(KEYBOARD), NOW))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("cliente");
    }

    @Test
    @DisplayName("Una orden PENDING se puede confirmar")
    void pendingOrderCanBeConfirmed() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);

        order.confirm();

        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Una orden ya confirmada no se puede confirmar otra vez")
    void confirmedOrderCannotBeConfirmedAgain() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);
        order.confirm();

        assertThatThrownBy(order::confirm)
                .isInstanceOf(InvalidOrderStateException.class)
                .hasMessageContaining("CONFIRMED a CONFIRMED");
    }

    @Test
    @DisplayName("Una orden confirmada se puede cancelar")
    void confirmedOrderCanBeCancelled() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);
        order.confirm();

        order.cancel();

        assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Una orden cancelada no se puede confirmar ni volver a cancelar")
    void cancelledOrderIsFinal() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);
        order.cancel();

        assertThatThrownBy(order::confirm).isInstanceOf(InvalidOrderStateException.class);
        assertThatThrownBy(order::cancel).isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    @DisplayName("Los ítems no se pueden modificar desde fuera del agregado")
    void itemsAreImmutable() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);

        assertThatThrownBy(() -> order.items().add(MONITOR))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Dos órdenes son iguales solo si tienen el mismo id (es una Entidad)")
    void equalityIsBasedOnIdentity() {
        Order order = Order.create("customer-1", List.of(KEYBOARD), NOW);
        Order sameIdentity = Order.restore(order.id(), "otro-cliente", List.of(MONITOR), OrderStatus.CANCELLED, order.createdAt());
        Order sameDataOtherId = Order.create("customer-1", List.of(KEYBOARD), NOW);

        assertThat(order).isEqualTo(sameIdentity);
        assertThat(order).isNotEqualTo(sameDataOtherId);
    }
}
