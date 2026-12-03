package com.example.orders.application.service;

import com.example.orders.domain.exception.InvalidOrderStateException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CancelOrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    private final FakeOrderRepositoryAdapter orderRepository = new FakeOrderRepositoryAdapter();
    private final FakeOrderNotificationAdapter notifications = new FakeOrderNotificationAdapter();
    private final CancelOrderService cancelOrderService = new CancelOrderService(orderRepository, notifications);

    @Test
    @DisplayName("Cancela la orden y avisa al cliente")
    void cancelsAndNotifies() {
        Order order = orderRepository.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), NOW));

        Order cancelled = cancelOrderService.cancelOrder(order.id());

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(notifications.sent).containsExactly("CANCELLED:" + order.id());
    }

    @Test
    @DisplayName("No se puede cancelar dos veces")
    void cannotCancelTwice() {
        Order order = orderRepository.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), NOW));
        cancelOrderService.cancelOrder(order.id());

        assertThatThrownBy(() -> cancelOrderService.cancelOrder(order.id()))
                .isInstanceOf(InvalidOrderStateException.class);
        assertThat(notifications.sent).hasSize(1);
    }
}
