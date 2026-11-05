package com.example.orders.application.port.in;

import com.example.orders.domain.model.Order;

/**
 * [CAPA] Aplicación
 * [ROL]  Puerto de ENTRADA (driving port / primary port) = caso de uso
 * [PUEDE DEPENDER DE] Dominio.
 *
 * <p>Un puerto de entrada es el "menú" de lo que la aplicación SABE HACER. Lo invocan los
 * adaptadores primarios (el {@code OrderController} REST, el {@code DemoDataLoader} de consola,
 * un test, un listener de Kafka...). Ninguno de ellos conoce la implementación: solo esta interfaz.</p>
 *
 * <p>Convención: una interfaz por caso de uso → nombres que "gritan" lo que hace el sistema
 * (Screaming Architecture).</p>
 */
public interface CreateOrderUseCase {

    Order createOrder(CreateOrderCommand command);
}
