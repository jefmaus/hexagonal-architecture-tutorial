package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Value Object: se compara por valor, es inmutable y se auto-valida. */
class MoneyTest {

    @Test
    @DisplayName("10 y 10.00 son el mismo dinero (igualdad por valor)")
    void equalityByValue() {
        assertThat(Money.of("10")).isEqualTo(Money.of("10.00"));
    }

    @Test
    @DisplayName("No existe el dinero negativo")
    void cannotBeNegative() {
        assertThatThrownBy(() -> Money.of("-1"))
                .isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("Las operaciones devuelven un Money nuevo (inmutabilidad)")
    void operationsReturnNewInstances() {
        Money ten = Money.of("10.00");

        Money result = ten.add(Money.of("5.25")).multiply(2);

        assertThat(result).isEqualTo(Money.of("30.50"));
        assertThat(ten).isEqualTo(Money.of("10.00"));
    }
}
