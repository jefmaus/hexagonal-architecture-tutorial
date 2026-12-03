package com.example.orders.application.service;

import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetOrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    private final FakeOrderRepositoryAdapter orderRepository = new FakeOrderRepositoryAdapter();
    private final GetOrderService getOrderService = new GetOrderService(orderRepository);

    @Test
    @DisplayName("Devuelve la orden si existe")
    void returnsExistingOrder() {
        Order order = orderRepository.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10"))), NOW));

        assertThat(getOrderService.getOrder(order.id())).isEqualTo(order);
        assertThat(getOrderService.getAllOrders()).containsExactly(order);
    }

    @Test
    @DisplayName("Lanza OrderNotFoundException si no existe")
    void failsWhenOrderDoesNotExist() {
        assertThatThrownBy(() -> getOrderService.getOrder(OrderId.newId()))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
