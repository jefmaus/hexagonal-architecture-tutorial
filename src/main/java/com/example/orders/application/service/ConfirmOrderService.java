package com.example.orders.application.service;

import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [CAPA] Aplicación
 * [ROL]  Servicio de aplicación = implementa {@link ConfirmOrderUseCase}
 * [PUEDE DEPENDER DE] Dominio + puertos. (Versión híbrida: también @Service/@Transactional de Spring.)
 *
 * <p>El patrón típico de un caso de uso que modifica algo:
 * <b>cargar → pedirle al dominio que cambie → guardar → avisar</b>.
 * Usa DOS puertos de salida (repositorio y notificación): el hexágono tiene varios "enchufes".</p>
 */
@Service
@Transactional
public class ConfirmOrderService implements ConfirmOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final OrderNotificationPort orderNotification;

    public ConfirmOrderService(OrderRepositoryPort orderRepository, OrderNotificationPort orderNotification) {
        this.orderRepository = orderRepository;
        this.orderNotification = orderNotification;
    }

    @Override
    public Order confirmOrder(OrderId id) {
        Order order = orderRepository.findById(id)                 // 1. cargar (puerto de salida)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.confirm();                                           // 2. regla de negocio (dominio)

        Order saved = orderRepository.save(order);                 // 3. guardar (puerto de salida)
        orderNotification.notifyOrderConfirmed(saved);             // 4. avisar (otro puerto de salida)
        return saved;
    }
}
