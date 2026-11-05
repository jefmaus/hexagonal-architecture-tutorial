package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * [CAPA] Infraestructura
 * [ROL]  Adaptador SECUNDARIO (driven adapter) de persistencia → implementa {@link OrderRepositoryPort}
 * [PUEDE DEPENDER DE] Aplicación (el puerto), Dominio, Spring, JPA.
 *
 * <p>Es el "enchufe" que conecta el puerto del núcleo con una base de datos real (H2 por JPA).
 * Su trabajo es solo TRADUCIR: dominio → entidad JPA → Spring Data, y de vuelta.
 * No contiene reglas de negocio.</p>
 *
 * <p>Activo en todos los perfiles excepto "inmemory". Con {@code --spring.profiles.active=inmemory}
 * Spring usa {@code InMemoryOrderRepositoryAdapter} en su lugar: mismo puerto, otro adaptador,
 * cero cambios en el núcleo. ¡Esa es la promesa de la arquitectura hexagonal!</p>
 */
@Component
@Profile("!inmemory")
public class OrderJpaAdapter implements OrderRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(OrderJpaAdapter.class);

    private final SpringDataOrderRepository repository;

    public OrderJpaAdapter(SpringDataOrderRepository repository) {
        this.repository = repository;
        log.info("[PERSISTENCIA] Adaptador activo para OrderRepositoryPort: JPA (base de datos)");
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity saved = repository.save(OrderJpaMapper.toEntity(order));
        return OrderJpaMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return repository.findById(id.value()).map(OrderJpaMapper::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return repository.findAllByOrderByCreatedAtAsc().stream()
                .map(OrderJpaMapper::toDomain)
                .toList();
    }
}
