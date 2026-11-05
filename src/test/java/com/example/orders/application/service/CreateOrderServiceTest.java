package com.example.orders.application.service;

import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderStatus;
import com.example.orders.infrastructure.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests de la capa de APLICACIÓN: el caso de uso se prueba conectándole adaptadores en memoria
 * a sus puertos de salida. Sin Spring y sin base de datos: así de fácil lo ponen los puertos.
 */
class CreateOrderServiceTest {

    private final InMemoryOrderRepositoryAdapter orderRepository = new InMemoryOrderRepositoryAdapter();
    private final CreateOrderService createOrderService = new CreateOrderService(orderRepository);

    @Test
    @DisplayName("Crea la orden, la guarda a través del puerto y la devuelve PENDING")
    void createsAndStoresOrder() {
        CreateOrderCommand command = new CreateOrderCommand("customer-1", List.of(
                new CreateOrderCommand.Item("SKU-1", "Teclado", 2, new BigDecimal("10.00"))));

        Order order = createOrderService.createOrder(command);

        assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.total()).isEqualTo(Money.of("20.00"));
        assertThat(orderRepository.findById(order.id())).contains(order);
    }

    @Test
    @DisplayName("Si se viola una regla del dominio, no se guarda nada")
    void doesNotStoreInvalidOrders() {
        CreateOrderCommand command = new CreateOrderCommand("customer-1", List.of(
                new CreateOrderCommand.Item("SKU-1", "Teclado", 0, new BigDecimal("10.00"))));

        assertThatThrownBy(() -> createOrderService.createOrder(command))
                .isInstanceOf(DomainException.class);
        assertThat(orderRepository.findAll()).isEmpty();
    }
}
