package com.example.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de arranque de Spring Boot.
 *
 * <p>Esta clase vive en la raíz del paquete para que el escaneo de componentes encuentre
 * todo lo que hay debajo (domain, application, infrastructure). Es "el enchufe a la pared":
 * pertenece al mundo exterior (framework), no al núcleo.</p>
 *
 * <pre>
 *  com.example.orders
 *   ├── domain          → el corazón: reglas de negocio puras (cero Spring)
 *   ├── application     → casos de uso + puertos (interfaces)
 *   └── infrastructure  → adaptadores: REST, JPA, notificaciones, configuración
 * </pre>
 */
@SpringBootApplication
public class HexagonalOrdersApplication {

    public static void main(String[] args) {
        SpringApplication.run(HexagonalOrdersApplication.class, args);
    }
}
