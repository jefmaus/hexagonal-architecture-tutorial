package com.example.orders.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * [CAPA] Infraestructura
 * [ROL]  Configuración (framework)
 * [PUEDE DEPENDER DE] Todo lo técnico.
 *
 * <p>Metadatos de la documentación OpenAPI. Swagger UI: http://localhost:8080/swagger-ui.html</p>
 *
 * <p>El paquete {@code config} es el lugar para el "pegamento" del framework. En la versión
 * <b>núcleo puro</b> (rama {@code nucleo-puro}) aquí vive también {@code UseCaseConfig}, que crea
 * los casos de uso a mano porque esas clases ya no llevan {@code @Service}.</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ordersOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Gestión de Órdenes · Arquitectura Hexagonal")
                .version("1.0")
                .description("API de ejemplo: el adaptador REST (driving) que invoca los puertos de entrada del núcleo."));
    }
}
