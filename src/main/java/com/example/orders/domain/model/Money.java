package com.example.orders.domain.model;

import com.example.orders.domain.exception.DomainException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Value Object
 * [PUEDE DEPENDER DE] Solo Java estándar y otras clases del dominio.
 *
 * <p>Un <b>Value Object</b> no tiene identidad: dos {@code Money} con el mismo monto SON el mismo
 * dinero. Es inmutable (sus operaciones devuelven uno nuevo) y se auto-valida: es imposible
 * construir un {@code Money} negativo. Así la regla vive en UN solo lugar.</p>
 *
 * <p>Usar {@code Money} en vez de un {@code BigDecimal} "suelto" da nombre al concepto del negocio
 * y evita errores (redondeos, negativos) en todo el código que lo usa.</p>
 */
public record Money(BigDecimal amount) {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private static final int SCALE = 2;

    public Money {
        Objects.requireNonNull(amount, "El monto no puede ser nulo");
        if (amount.signum() < 0) {
            throw new DomainException("El dinero no puede ser negativo: " + amount);
        }
        // Normalizamos la escala para que 10 y 10.00 sean "el mismo dinero" (equals por valor).
        amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount);
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount));
    }

    public Money add(Money other) {
        return new Money(this.amount.add(other.amount));
    }

    public Money multiply(int factor) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)));
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
