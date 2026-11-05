package com.example.orders.infrastructure.adapter.in.web;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.in.ConfirmOrderUseCase;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderId;
import com.example.orders.infrastructure.adapter.in.web.dto.CreateOrderRequest;
import com.example.orders.infrastructure.adapter.in.web.dto.OrderResponse;
import com.example.orders.infrastructure.adapter.in.web.mapper.OrderWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * [CAPA] Infraestructura
 * [ROL]  Adaptador PRIMARIO (driving adapter) REST
 * [PUEDE DEPENDER DE] Puertos de ENTRADA, Dominio, Spring Web. NUNCA de adaptadores de salida.
 *
 * <p>Un controller hexagonal es "delgado": traduce HTTP → caso de uso → HTTP. Nada más.
 * Fíjate en que depende de INTERFACES ({@link CreateOrderUseCase}…), no de los servicios concretos,
 * y que no sabe nada de JPA, H2 ni de cómo se notifica al cliente.</p>
 *
 * <pre>
 *   POST /api/orders                → CreateOrderUseCase
 *   GET  /api/orders                → GetOrderUseCase.getAllOrders
 *   GET  /api/orders/{id}           → GetOrderUseCase.getOrder
 *   POST /api/orders/{id}/confirm   → ConfirmOrderUseCase
 *   POST /api/orders/{id}/cancel    → CancelOrderUseCase
 * </pre>
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           GetOrderUseCase getOrderUseCase,
                           ConfirmOrderUseCase confirmOrderUseCase,
                           CancelOrderUseCase cancelOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.createOrder(OrderWebMapper.toCommand(request));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(order.id())
                .toUri();
        return ResponseEntity.created(location).body(OrderWebMapper.toResponse(order));
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return getOrderUseCase.getAllOrders().stream()
                .map(OrderWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return OrderWebMapper.toResponse(getOrderUseCase.getOrder(new OrderId(id)));
    }

    @PostMapping("/{id}/confirm")
    public OrderResponse confirmOrder(@PathVariable UUID id) {
        return OrderWebMapper.toResponse(confirmOrderUseCase.confirmOrder(new OrderId(id)));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID id) {
        return OrderWebMapper.toResponse(cancelOrderUseCase.cancelOrder(new OrderId(id)));
    }
}
