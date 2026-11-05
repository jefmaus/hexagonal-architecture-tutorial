package com.example.orders;

import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderRepositoryPort;
import com.example.orders.domain.model.Order;
import com.example.orders.infrastructure.adapter.out.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 🔌 La prueba de que los adaptadores son intercambiables:
 * con el perfil "inmemory" Spring enchufa OTRO adaptador al MISMO puerto,
 * y los mismos casos de uso siguen funcionando sin cambiar una línea.
 */
@SpringBootTest(properties = "app.demo-data.enabled=false")
@ActiveProfiles("inmemory")
class InMemoryProfileIntegrationTest {

    @Autowired
    private OrderRepositoryPort orderRepository;

    @Autowired
    private CreateOrderUseCase createOrderUseCase;

    @Autowired
    private GetOrderUseCase getOrderUseCase;

    @Test
    @DisplayName("Con el perfil 'inmemory' el puerto de persistencia lo implementa el adaptador en memoria")
    void inMemoryAdapterIsPluggedIn() {
        assertThat(orderRepository).isInstanceOf(InMemoryOrderRepositoryAdapter.class);
    }

    @Test
    @DisplayName("Los mismos casos de uso funcionan con otro adaptador")
    void sameUseCasesWorkWithAnotherAdapter() {
        Order created = createOrderUseCase.createOrder(new CreateOrderCommand("customer-1", List.of(
                new CreateOrderCommand.Item("SKU-1", "Teclado", 1, new BigDecimal("10")))));

        assertThat(getOrderUseCase.getOrder(created.id())).isEqualTo(created);
    }
}
