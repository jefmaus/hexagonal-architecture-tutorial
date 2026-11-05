package com.example.orders.application.port.out;

import com.example.orders.domain.model.Order;

/**
 * [CAPA] Aplicación
 * [ROL]  Puerto de SALIDA (driven port)
 * [PUEDE DEPENDER DE] Dominio.
 *
 * <p>El caso de uso quiere "avisar al cliente". ¿Por email? ¿SMS? ¿Kafka? ¿Slack?
 * No le importa: eso lo decide el adaptador que implemente este puerto.
 * Hoy es {@code LoggingOrderNotificationAdapter} (escribe en el log); mañana puede ser un
 * {@code EmailOrderNotificationAdapter} sin tocar ni una línea del núcleo.</p>
 */
public interface OrderNotificationPort {

    void notifyOrderConfirmed(Order order);

    void notifyOrderCancelled(Order order);
}
