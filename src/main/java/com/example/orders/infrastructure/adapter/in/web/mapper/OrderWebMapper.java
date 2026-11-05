package com.example.orders.infrastructure.adapter.in.web.mapper;

import com.example.orders.application.port.in.CreateOrderCommand;
import com.example.orders.domain.model.Order;
import com.example.orders.infrastructure.adapter.in.web.dto.CreateOrderRequest;
import com.example.orders.infrastructure.adapter.in.web.dto.OrderItemResponse;
import com.example.orders.infrastructure.adapter.in.web.dto.OrderResponse;

/**
 * [CAPA] Infraestructura
 * [ROL]  Mapper del adaptador REST (DTO HTTP ⇄ Command / Dominio)
 * [PUEDE DEPENDER DE] DTOs web, puertos de entrada (Command) y Dominio.
 *
 * <pre>
 *   JSON ─▶ CreateOrderRequest ─toCommand()─▶ CreateOrderCommand ─▶ caso de uso
 *   JSON ◀─ OrderResponse ◀─toResponse()───── Order (dominio)     ◀─ caso de uso
 * </pre>
 */
public final class OrderWebMapper {

    private OrderWebMapper() {
    }

    public static CreateOrderCommand toCommand(CreateOrderRequest request) {
        return new CreateOrderCommand(
                request.customerId(),
                request.items().stream()
                        .map(item -> new CreateOrderCommand.Item(
                                item.productId(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice()))
                        .toList());
    }

    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.id().toString(),
                order.customerId(),
                order.status().name(),
                order.items().stream()
                        .map(item -> new OrderItemResponse(
                                item.productId(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice().amount(),
                                item.subtotal().amount()))
                        .toList(),
                order.total().amount(),
                order.createdAt());
    }
}
