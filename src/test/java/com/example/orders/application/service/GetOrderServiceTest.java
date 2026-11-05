package com.example.orders.application.service;

import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.infrastructure.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetOrderServiceTest {

    private final InMemoryOrderRepositoryAdapter orderRepository = new InMemoryOrderRepositoryAdapter();
    private final GetOrderService getOrderService = new GetOrderService(orderRepository);

    @Test
    @DisplayName("Devuelve la orden si existe")
    void returnsExistingOrder() {
        Order order = orderRepository.save(Order.create("customer-1",
                List.of(new OrderItem("SKU-1", "Teclado", 1, Money.of("10")))));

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
