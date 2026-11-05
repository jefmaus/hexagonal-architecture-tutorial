package com.example.orders.application.service;

import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * [CAPA] Aplicación
 * [ROL]  Servicio de aplicación (consultas) = implementa {@link GetOrderUseCase}
 * [PUEDE DEPENDER DE] Dominio + puertos. (Versión híbrida: también @Service/@Transactional de Spring.)
 */
@Service
@Transactional(readOnly = true)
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
