package com.example.orders.infrastructure.adapter.out.notification;

import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.domain.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * [CAPA] Infraestructura
 * [ROL]  Adaptador SECUNDARIO (driven adapter) de notificaciones → implementa {@link OrderNotificationPort}
 * [PUEDE DEPENDER DE] Aplicación (el puerto), Dominio, librerías técnicas (SLF4J, Spring).
 *
 * <p>Simula el envío de un email escribiendo en el log. Para enviar emails de verdad crearías un
 * {@code EmailOrderNotificationAdapter} (con JavaMailSender, SendGrid, SES…) que implemente el
 * mismo puerto, y borrarías o desactivarías este. El núcleo no cambia.</p>
 */
@Component
public class LoggingOrderNotificationAdapter implements OrderNotificationPort {

    private static final Logger log = LoggerFactory.getLogger(LoggingOrderNotificationAdapter.class);

    @Override
    public void notifyOrderConfirmed(Order order) {
        log.info("[NOTIFICACION] Para el cliente {}: tu orden {} fue CONFIRMADA. Total: {}",
                order.customerId(), order.id(), order.total());
    }

    @Override
    public void notifyOrderCancelled(Order order) {
        log.info("[NOTIFICACION] Para el cliente {}: tu orden {} fue CANCELADA.",
                order.customerId(), order.id());
    }
}
