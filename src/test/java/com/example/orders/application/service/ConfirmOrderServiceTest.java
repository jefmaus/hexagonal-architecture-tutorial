package com.example.orders.application.service;

import com.example.orders.domain.exception.InvalidOrderStateException;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfirmOrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    private final FakeOrderRepositoryAdapter orderRepository = new FakeOrderRepositoryAdapter();
    private final FakeOrderNotificationAdapter notifications = new FakeOrderNotificationAdapter();
    private final ConfirmOrderService confirmOrderService = new ConfirmOrderService(orderRepository, notifications);

    @Test
    @DisplayName("Confirma la orden, la guarda y avisa al cliente")
    void confirmsAndNotifies() {
        Order order = storedPendingOrder();

        Order confirmed = confirmOrderService.confirmOrder(order.id());

        assertThat(confirmed.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(orderRepository.findById(order.id())).get()
                .extracting(Order::status).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(notifications.sent).containsExactly("CONFIRMED:" + order.id());
    }

    @Test
    @DisplayName("Si la orden no existe, falla y no avisa a nadie")
    void failsWhenOrderDoesNotExist() {
        assertThatThrownBy(() -> confirmOrderService.confirmOrder(OrderId.newId()))
                .isInstanceOf(OrderNotFoundException.class);
        assertThat(notifications.sent).isEmpty();
    }

    @Test
    @DisplayName("Si el dominio rechaza la transición, no se avisa al cliente")
    void doesNotNotifyWhenDomainRejects() {
        Order order = storedPendingOrder();
        order.cancel();
        orderRepository.save(order);

        assertThatThrownBy(() -> confirmOrderService.confirmOrder(order.id()))
                .isInstanceOf(InvalidOrderStateException.class);
        assertThat(notifications.sent).isEmpty();
    }

    private Order storedPendingOrder() {
        return orderRepository.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), NOW));
    }
}
