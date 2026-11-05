package com.example.orders.application.service;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

/**
 * [CAPA] Aplicación
 * [ROL]  Servicio de aplicación = implementa {@link CancelOrderUseCase}
 * [PUEDE DEPENDER DE] Dominio + puertos. Cero Spring: lo crea {@code UseCaseConfig}.
 */
public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final OrderNotificationPort orderNotification;

    public CancelOrderService(OrderRepositoryPort orderRepository, OrderNotificationPort orderNotification) {
        this.orderRepository = orderRepository;
        this.orderNotification = orderNotification;
    }

    @Override
    public Order cancelOrder(OrderId id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.cancel();

        Order saved = orderRepository.save(order);
        orderNotification.notifyOrderCancelled(saved);
        return saved;
    }
}
