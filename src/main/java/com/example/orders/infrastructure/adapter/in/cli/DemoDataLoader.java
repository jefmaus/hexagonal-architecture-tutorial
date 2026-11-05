package com.example.orders.infrastructure.adapter.in.cli;

import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.domain.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * [CAPA] Infraestructura
 * [ROL]  Adaptador PRIMARIO (driving adapter) de consola / arranque
 * [PUEDE DEPENDER DE] Puertos de ENTRADA, Dominio, Spring.
 *
 * <p>Carga datos de ejemplo al arrancar. Lo interesante: usa EXACTAMENTE los mismos puertos de
 * entrada que el {@code OrderController}. El núcleo no distingue si lo llama una petición HTTP,
 * un comando de consola, un mensaje de Kafka o un test. Eso es la "simetría" del hexágono:
 * muchos adaptadores, un solo núcleo.</p>
 *
 * <p>Se desactiva con {@code app.demo-data.enabled=false}.</p>
 */
@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final CreateOrderUseCase createOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;

    public DemoDataLoader(CreateOrderUseCase createOrderUseCase, ConfirmOrderUseCase confirmOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
    }

    @Override
    public void run(String... args) {
        Order laptopOrder = createOrderUseCase.createOrder(new CreateOrderCommand("customer-ana", List.of(
                new CreateOrderCommand.Item("SKU-LAPTOP", "Portátil 14\"", 1, new BigDecimal("1299.90")),
                new CreateOrderCommand.Item("SKU-MOUSE", "Ratón inalámbrico", 2, new BigDecimal("24.50")))));
        confirmOrderUseCase.confirmOrder(laptopOrder.id());

        Order bookOrder = createOrderUseCase.createOrder(new CreateOrderCommand("customer-luis", List.of(
                new CreateOrderCommand.Item("SKU-BOOK-DDD", "Libro: Domain-Driven Design", 1, new BigDecimal("54.99")))));

        log.info("[DEMO] Órdenes de ejemplo creadas: {} (CONFIRMED) y {} (PENDING)", laptopOrder.id(), bookOrder.id());
    }
}
