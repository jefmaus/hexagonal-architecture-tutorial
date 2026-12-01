package com.example.orders.infrastructure.adapter.in.web;

import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.exception.InvalidOrderStateException;
import com.example.orders.domain.exception.OrderNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * [CAPA] Infraestructura
 * [ROL]  Parte del adaptador PRIMARIO REST: traduce excepciones del dominio a HTTP
 * [PUEDE DEPENDER DE] Dominio (sus excepciones), Spring Web.
 *
 * <p>El dominio lanza excepciones con significado de negocio; aquí se decide qué código HTTP
 * corresponde. Si mañana añades un adaptador gRPC, tendrá su propia traducción
 * (NOT_FOUND, FAILED_PRECONDITION…) sin tocar el dominio.</p>
 *
 * <table>
 *   <tr><th>Excepción de dominio</th><th>HTTP</th></tr>
 *   <tr><td>OrderNotFoundException</td><td>404 Not Found</td></tr>
 *   <tr><td>InvalidOrderStateException</td><td>409 Conflict</td></tr>
 *   <tr><td>DomainException (otras reglas)</td><td>422 Unprocessable Content</td></tr>
 *   <tr><td>Validación del DTO</td><td>400 Bad Request</td></tr>
 *   <tr><td>Cualquier otra Exception (inesperada)</td><td>500 Internal Server Error</td></tr>
 * </table>
 *
 * <p>Las respuestas usan {@link ProblemDetail} (estándar RFC 9457).</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
        log.warn("Orden no encontrada: {}", ex.getMessage());
        return problem(HttpStatus.NOT_FOUND, "Orden no encontrada", ex.getMessage());
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ProblemDetail handleInvalidOrderState(InvalidOrderStateException ex) {
        log.warn("Transición de estado no permitida: {}", ex.getMessage());
        ProblemDetail problem = problem(HttpStatus.CONFLICT, "Transición de estado no permitida", ex.getMessage());
        problem.setProperty("currentStatus", ex.currentStatus().name());
        problem.setProperty("targetStatus", ex.targetStatus().name());
        return problem;
    }

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainRule(DomainException ex) {
        log.warn("Regla de negocio violada: {}", ex.getMessage());
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Regla de negocio violada", ex.getMessage());
    }

    /**
     * Red de seguridad: cualquier excepción que no encaje en los handlers anteriores.
     * Se registra con su stack trace (ERROR) y al cliente solo le llega un mensaje genérico,
     * para no filtrar detalles internos.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Error inesperado", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", "Ocurrió un error inesperado");
    }

    /** Errores de validación del DTO (@NotBlank, @Positive…): devolvemos qué campo falló y por qué. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        log.warn("Petición inválida: {}", errors);
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Petición inválida",
                "Uno o más campos no son válidos");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
