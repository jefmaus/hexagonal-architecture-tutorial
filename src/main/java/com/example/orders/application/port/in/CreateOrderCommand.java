package com.example.orders.application.port.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * [CAPA] Aplicación
 * [ROL]  Command (modelo de entrada del caso de uso {@link CreateOrderUseCase})
 * [PUEDE DEPENDER DE] Java estándar.
 *
 * <p>¿Por qué no recibir directamente el {@code CreateOrderRequest} del controller? Porque ese DTO
 * pertenece al adaptador REST (tiene anotaciones de validación HTTP/JSON). Si el caso de uso lo
 * recibiera, el núcleo dependería de la web. El Command es el "idioma" del caso de uso,
 * igual para REST, consola, Kafka o tests.</p>
 */
public record CreateOrderCommand(String customerId, List<Item> items) {

    public CreateOrderCommand {
        Objects.requireNonNull(items, "items");
        items = List.copyOf(items);
    }

    /** Datos de cada línea tal como llegan al caso de uso (aún no son {@code OrderItem} del dominio). */
    public record Item(String productId, String productName, int quantity, BigDecimal unitPrice) {
    }
}
