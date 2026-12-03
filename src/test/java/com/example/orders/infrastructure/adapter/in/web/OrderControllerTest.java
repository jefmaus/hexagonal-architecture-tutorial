package com.example.orders.infrastructure.adapter.in.web;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.exception.InvalidOrderStateException;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Money;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test del ADAPTADOR PRIMARIO REST, aislado del resto: solo se levanta la capa web
 * y los puertos de entrada se sustituyen por mocks. Comprueba la traducción HTTP ⇄ caso de uso,
 * no las reglas de negocio (esas ya las prueban los tests del dominio).
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String VALID_REQUEST = """
            {
              "customerId": "customer-1",
              "items": [
                { "productId": "SKU-1", "productName": "Teclado", "quantity": 2, "unitPrice": 10.00 }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateOrderUseCase createOrderUseCase;
    @MockitoBean
    private GetOrderUseCase getOrderUseCase;
    @MockitoBean
    private ConfirmOrderUseCase confirmOrderUseCase;
    @MockitoBean
    private CancelOrderUseCase cancelOrderUseCase;

    @Test
    @DisplayName("POST /api/orders → 201 Created + Location + JSON de la orden")
    void createOrder() throws Exception {
        Order order = Order.create("customer-1", List.of(new OrderItem("SKU-1", "Teclado", 2, Money.of("10.00"))), Instant.now());
        given(createOrderUseCase.createOrder(any())).willReturn(order);

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/orders/" + order.id())))
                .andExpect(jsonPath("$.id").value(order.id().toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.total").value(20.0))
                .andExpect(jsonPath("$.items[0].subtotal").value(20.0));
    }

    @Test
    @DisplayName("POST con datos inválidos → 400 y el caso de uso ni se entera")
    void rejectsInvalidRequest() throws Exception {
        String invalid = """
                { "customerId": "", "items": [ { "productId": "SKU-1", "productName": "Teclado", "quantity": 0, "unitPrice": 10 } ] }
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Petición inválida"))
                .andExpect(jsonPath("$.errors.customerId").exists())
                .andExpect(jsonPath("$['errors']['items[0].quantity']").exists());

        verifyNoInteractions(createOrderUseCase);
    }

    @Test
    @DisplayName("OrderNotFoundException del dominio → 404")
    void orderNotFound() throws Exception {
        OrderId id = OrderId.newId();
        given(getOrderUseCase.getOrder(id)).willThrow(new OrderNotFoundException(id));

        mockMvc.perform(get("/api/orders/{id}", id.value()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Orden no encontrada"));
    }

    @Test
    @DisplayName("InvalidOrderStateException del dominio → 409")
    void invalidStateTransition() throws Exception {
        OrderId id = OrderId.newId();
        given(confirmOrderUseCase.confirmOrder(id))
                .willThrow(new InvalidOrderStateException(id, OrderStatus.CANCELLED, OrderStatus.CONFIRMED));

        mockMvc.perform(post("/api/orders/{id}/confirm", id.value()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.currentStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.targetStatus").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Otra regla de negocio violada (DomainException) → 422")
    void domainRuleViolation() throws Exception {
        given(createOrderUseCase.createOrder(any())).willThrow(new DomainException("Regla rota"));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Regla rota"));
    }

    @Test
    @DisplayName("Error inesperado → 500 genérico, sin filtrar el mensaje interno")
    void unexpectedError() throws Exception {
        OrderId id = OrderId.newId();
        given(getOrderUseCase.getOrder(id)).willThrow(new RuntimeException("secreto interno"));

        mockMvc.perform(get("/api/orders/{id}", id.value()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Error interno"))
                .andExpect(jsonPath("$.detail").value("Ocurrió un error inesperado"));
    }
}
