package com.example.orders.infrastructure.adapter.in.web;

import com.example.orders.domain.exception.DomainException;
import com.example.orders.domain.exception.InvalidOrderStateException;
import com.example.orders.domain.exception.OrderNotFoundException;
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
 * </table>
 *
 * <p>Las respuestas usan {@link ProblemDetail} (estándar RFC 9457).</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Orden no encontrada", ex.getMessage());
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ProblemDetail handleInvalidOrderState(InvalidOrderStateException ex) {
        ProblemDetail problem = problem(HttpStatus.CONFLICT, "Transición de estado no permitida", ex.getMessage());
        problem.setProperty("currentStatus", ex.currentStatus().name());
        problem.setProperty("targetStatus", ex.targetStatus().name());
        return problem;
    }

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainRule(DomainException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Regla de negocio violada", ex.getMessage());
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
