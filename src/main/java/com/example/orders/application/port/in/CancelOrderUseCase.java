package com.example.orders.application.port.in;

import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;

/**
 * [CAPA] Aplicación
 * [ROL]  Puerto de ENTRADA (caso de uso)
 * [PUEDE DEPENDER DE] Dominio.
 */
public interface CancelOrderUseCase {

    /**
     * @throws com.example.orders.domain.exception.OrderNotFoundException     si no existe
     * @throws com.example.orders.domain.exception.InvalidOrderStateException si ya está cancelada
     */
    Order cancelOrder(OrderId id);
}
