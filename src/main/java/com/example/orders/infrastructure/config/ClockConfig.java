package com.example.orders.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * [CAPA] Infraestructura
 * [ROL]  Configuración (framework)
 * [PUEDE DEPENDER DE] Todo lo técnico.
 *
 * <p>Proporciona el reloj del sistema. Los casos de uso piden la hora a este {@link Clock}
 * en lugar de llamar a {@code Instant.now()}, y se la pasan al dominio. En los tests se puede
 * sustituir por {@code Clock.fixed(...)} para controlar la hora.</p>
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
