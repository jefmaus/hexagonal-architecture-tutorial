package com.example.orders.application.service;

import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

import java.util.List;

/**
 * [CAPA] Aplicación
 * [ROL]  Servicio de aplicación (consultas) = implementa {@link GetOrderUseCase}
 * [PUEDE DEPENDER DE] Dominio + puertos. Cero Spring: lo crea {@code UseCaseConfig}.
 */
public class GetOrderService implements GetOrderUseCase {

    private final OrderRepositoryPort orderRepository;

    public GetOrderService(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order getOrder(OrderId id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
