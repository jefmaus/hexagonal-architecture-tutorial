package com.example.orders.application.port.in;

import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

import java.util.List;

/**
 * [CAPA] Aplicación
 * [ROL]  Puerto de ENTRADA (caso de uso de consulta)
 * [PUEDE DEPENDER DE] Dominio.
 *
 * <p>Agrupa las consultas de órdenes. Las consultas no cambian el estado, por eso es razonable
 * tenerlas juntas en un solo puerto.</p>
 */
public interface GetOrderUseCase {

    /** @throws com.example.orders.domain.exception.OrderNotFoundException si no existe */
    Order getOrder(OrderId id);

    List<Order> getAllOrders();
}
