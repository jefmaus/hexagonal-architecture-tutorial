package com.example.orders;

import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;

/**
 * El caso de uso es la frontera de la transacción: "todo o nada".
 *
 * <p>Si el aviso al cliente falla DESPUÉS de guardar, el cambio de estado se deshace (rollback).
 * Este test pasa igual en la versión híbrida (@Transactional en el servicio) y en la rama
 * 'nucleo-puro' (transacción aplicada desde UseCaseConfig): el comportamiento no cambia.</p>
 */
@SpringBootTest(properties = "app.demo-data.enabled=false")
class UseCaseTransactionIntegrationTest {

    @MockitoBean
    private OrderNotificationPort orderNotification;

    @Autowired
    private CreateOrderUseCase createOrderUseCase;

    @Autowired
    private ConfirmOrderUseCase confirmOrderUseCase;

    @Autowired
    private GetOrderUseCase getOrderUseCase;

    @Test
    @DisplayName("Si falla la notificación, la confirmación se deshace (rollback)")
    void rollsBackWhenNotificationFails() {
        Order order = createOrderUseCase.createOrder(new CreateOrderCommand("customer-1", List.of(
                new CreateOrderCommand.Item("SKU-1", "Teclado", 1, new BigDecimal("10")))));
        willThrow(new IllegalStateException("Servidor de correo caído"))
                .given(orderNotification).notifyOrderConfirmed(any());

        assertThatThrownBy(() -> confirmOrderUseCase.confirmOrder(order.id()))
                .hasMessage("Servidor de correo caído");

        assertThat(getOrderUseCase.getOrder(order.id()).status()).isEqualTo(OrderStatus.PENDING);
    }
}
