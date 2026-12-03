package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Test del ADAPTADOR SECUNDARIO de persistencia contra una base de datos real (H2).
 * Verifica que el mapeo dominio ⇄ JPA no pierde información: lo que entra, sale igual.
 */
@DataJpaTest
@Import(OrderJpaAdapter.class)
class OrderJpaAdapterTest {

    @Autowired
    private OrderJpaAdapter adapter;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Guarda y reconstruye el agregado completo (orden + ítems)")
    void savesAndRestoresAggregate() {
        Order order = Order.create("customer-1", List.of(
                new OrderItem("SKU-1", "Teclado", 2, Money.of("10.00")),
                new OrderItem("SKU-2", "Monitor", 1, Money.of("150.50"))), Instant.now());

        adapter.save(order);
        flushAndClear();

        Order restored = adapter.findById(order.id()).orElseThrow();
        assertThat(restored.id()).isEqualTo(order.id());
        assertThat(restored.customerId()).isEqualTo("customer-1");
        assertThat(restored.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(restored.items()).containsExactlyElementsOf(order.items());
        assertThat(restored.total()).isEqualTo(Money.of("170.50"));
        assertThat(restored.createdAt()).isCloseTo(order.createdAt(), within(1, ChronoUnit.MILLIS));
    }

    @Test
    @DisplayName("Persiste los cambios de estado")
    void persistsStatusChanges() {
        Order order = adapter.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), Instant.now()));
        flushAndClear();

        order.confirm();
        adapter.save(order);
        flushAndClear();

        assertThat(adapter.findById(order.id())).get()
                .extracting(Order::status).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("findAll devuelve todas las órdenes")
    void findsAll() {
        adapter.save(Order.create("customer-1", List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), Instant.now()));
        adapter.save(Order.create("customer-2", List.of(new OrderItem("SKU-2", "Monitor", 1, Money.of("99"))), Instant.now()));
        flushAndClear();

        assertThat(adapter.findAll()).extracting(Order::customerId)
                .containsExactlyInAnyOrder("customer-1", "customer-2");
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
