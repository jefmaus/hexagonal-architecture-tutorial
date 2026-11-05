package com.example.orders.infrastructure.adapter.out.persistence.inmemory;

import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * [CAPA] Infraestructura
 * [ROL]  Adaptador SECUNDARIO alternativo → implementa el MISMO {@link OrderRepositoryPort}
 * [PUEDE DEPENDER DE] Aplicación (el puerto), Dominio, Spring.
 *
 * <p>🔌 La demostración de "adaptadores intercambiables vía puertos":</p>
 * <pre>
 *   ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
 * </pre>
 * <p>…y las órdenes se guardan en un {@code Map} en vez de en la base de datos. Ni el controller,
 * ni los casos de uso, ni el dominio cambian una sola línea.</p>
 *
 * <p>Bonus: los tests de los servicios de aplicación usan este adaptador. Por eso son rapidísimos
 * y no necesitan Spring ni base de datos.</p>
 */
@Component
@Profile("inmemory")
public class InMemoryOrderRepositoryAdapter implements OrderRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(InMemoryOrderRepositoryAdapter.class);

    private final Map<OrderId, Order> storage = new ConcurrentHashMap<>();

    public InMemoryOrderRepositoryAdapter() {
        log.info("[PERSISTENCIA] Adaptador activo para OrderRepositoryPort: EN MEMORIA (Map)");
    }

    @Override
    public Order save(Order order) {
        storage.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Order> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Order::createdAt))
                .toList();
    }
}
