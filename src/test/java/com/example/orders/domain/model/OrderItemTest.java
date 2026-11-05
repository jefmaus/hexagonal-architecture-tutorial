package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderItemTest {

    @Test
    @DisplayName("El subtotal es precio unitario × cantidad")
    void subtotal() {
        OrderItem item = new OrderItem("SKU-1", "Teclado", 3, Money.of("19.99"));

        assertThat(item.subtotal()).isEqualTo(Money.of("59.97"));
    }

    @Test
    @DisplayName("La cantidad debe ser mayor que cero")
    void quantityMustBePositive() {
        assertThatThrownBy(() -> new OrderItem("SKU-1", "Teclado", 0, Money.of("10")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("cantidad");
    }

    @Test
    @DisplayName("El precio debe ser mayor que cero")
    void priceMustBePositive() {
        assertThatThrownBy(() -> new OrderItem("SKU-1", "Teclado", 1, Money.ZERO))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("precio");
    }
}
