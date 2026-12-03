package com.example.orders.application.service;

import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Adaptador FALSO para tests: implementa el puerto de persistencia guardando las órdenes en un {@code Map}.
 * El caso de uso solo ve {@link OrderRepositoryPort}, así que no nota que no hay base de datos detrás.
 * Sin Spring, sin H2, sin Mockito: los tests de servicios se ejecutan en milisegundos.
 */
class FakeOrderRepositoryAdapter implements OrderRepositoryPort {

    private final Map<OrderId, Order> orders = new LinkedHashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }
}
