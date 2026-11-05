package com.example.orders.infrastructure.adapter.out.persistence.jpa;

import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;

/**
 * [CAPA] Infraestructura
 * [ROL]  Mapper del adaptador de persistencia (dominio ⇄ modelo JPA)
 * [PUEDE DEPENDER DE] Dominio + modelo JPA de este paquete.
 *
 * <p>Es la "aduana" entre los dos mundos. Gracias a él, el dominio no tiene anotaciones JPA y la
 * tabla puede evolucionar sin romper las reglas de negocio. Sí, es código extra: es el precio
 * (consciente) de mantener el núcleo independiente.</p>
 */
final class OrderJpaMapper {

    private OrderJpaMapper() {
    }

    static OrderJpaEntity toEntity(Order order) {
        return new OrderJpaEntity(
                order.id().value(),
                order.customerId(),
                order.status().name(),
                order.createdAt(),
                order.items().stream()
                        .map(item -> new OrderItemEmbeddable(
                                item.productId(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice().amount()))
                        .toList());
    }

    static Order toDomain(OrderJpaEntity entity) {
        return Order.restore(
                new OrderId(entity.getId()),
                entity.getCustomerId(),
                entity.getItems().stream()
                        .map(item -> new OrderItem(
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                Money.of(item.getUnitPrice())))
                        .toList(),
                OrderStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt());
    }
}
