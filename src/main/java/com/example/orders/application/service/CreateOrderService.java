package com.example.orders.application.service;

import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * [CAPA] Aplicación
 * [ROL]  Servicio de aplicación = implementación del caso de uso {@link CreateOrderUseCase}
 * [PUEDE DEPENDER DE] Dominio + puertos. (Versión híbrida: también @Service/@Transactional de Spring.)
 *
 * <p>Un servicio de aplicación ORQUESTA, no decide reglas de negocio:</p>
 * <ol>
 *   <li>Traduce el Command a objetos del dominio.</li>
 *   <li>Le pide al dominio que haga su trabajo ({@link Order#create} valida las reglas).</li>
 *   <li>Usa un puerto de salida para persistir.</li>
 * </ol>
 *
 * <p>Depende de {@link OrderRepositoryPort} (una interfaz), nunca de JPA. Spring inyecta la
 * implementación que haya disponible ({@code OrderJpaAdapter}; en los tests, un adaptador falso)
 * sin que esta clase se entere.</p>
 */
@Service
@Transactional
public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepositoryPort orderRepository;

    public CreateOrderService(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order createOrder(CreateOrderCommand command) {
        List<OrderItem> items = command.items().stream()
                .map(item -> new OrderItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        Money.of(item.unitPrice())))
                .toList();

        Order order = Order.create(command.customerId(), items, Instant.now());

        return orderRepository.save(order);
    }
}
