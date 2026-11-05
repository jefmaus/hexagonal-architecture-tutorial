package com.example.orders.application.port.out;

import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

import java.util.List;
import java.util.Optional;

/**
 * [CAPA] Aplicación
 * [ROL]  Puerto de SALIDA (driven port / secondary port)
 * [PUEDE DEPENDER DE] Dominio.
 *
 * <p>🔑 AQUÍ OCURRE LA INVERSIÓN DE DEPENDENCIAS (la "D" de SOLID).</p>
 *
 * <p>El caso de uso NECESITA guardar órdenes, pero no quiere depender de JPA. Entonces el
 * núcleo DEFINE el contrato que necesita (esta interfaz, hablando en términos del dominio:
 * {@link Order}, {@link OrderId}) y la infraestructura lo IMPLEMENTA:</p>
 *
 * <pre>
 *   CreateOrderService ──usa──▶ OrderRepositoryPort ◀──implementa── OrderJpaAdapter
 *       (aplicación)              (aplicación)                     (infraestructura)
 * </pre>
 *
 * <p>La flecha de dependencia del código apunta HACIA DENTRO aunque el flujo de datos vaya
 * hacia fuera (hacia la base de datos). Implementaciones en este proyecto:
 * {@code OrderJpaAdapter} (H2/JPA) e {@code InMemoryOrderRepositoryAdapter} (perfil "inmemory").</p>
 */
public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findById(OrderId id);

    List<Order> findAll();
}
