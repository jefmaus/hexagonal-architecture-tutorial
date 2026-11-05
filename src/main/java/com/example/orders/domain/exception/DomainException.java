package com.example.orders.domain.exception;

/**
 * [CAPA] Dominio (núcleo)
 * [ROL]  Excepción de dominio (base)
 * [PUEDE DEPENDER DE] Nada.
 *
 * <p>Se lanza cuando se viola una regla de negocio. Habla el idioma del negocio, no el de HTTP:
 * el dominio NO sabe qué es un "422" o un "409". Es el adaptador web
 * ({@code GlobalExceptionHandler}) quien traduce esta excepción a una respuesta HTTP.</p>
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
