package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * [CAPA] Infraestructura
 * [ROL]  Detalle técnico del adaptador de persistencia (repositorio de Spring Data)
 * [PUEDE DEPENDER DE] Spring Data JPA.
 *
 * <p>⚠️ Esto NO es el puerto. Es una herramienta que USA el adaptador {@link OrderJpaAdapter}.
 * Trabaja con {@link OrderJpaEntity}, nunca con el {@code Order} del dominio.
 * Error común: inyectar este repositorio directamente en el servicio de aplicación;
 * eso ataría el núcleo a JPA.</p>
 */
public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, UUID> {

    List<OrderJpaEntity> findAllByOrderByCreatedAtAsc();
}
