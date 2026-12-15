package dev.expensetracker.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte las excepciones de la API en respuestas RFC 9457 ({@code application/problem+json}). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Traduce un {@link ApiException} en una respuesta con su estado y su mensaje.
     *
     * @param ex excepción de negocio lanzada por un servicio
     * @return el detalle del problema que recibirá el cliente
     */
    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex) {
        return ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
    }

    /**
     * Red de seguridad ante condiciones de carrera con las restricciones únicas de la base de datos.
     *
     * Devuelve 409 cuando, por ejemplo, dos peticiones simultáneas intentan registrar el mismo email.
     *
     * @param ex violación de integridad detectada por la base de datos
     * @return el detalle del problema con estado 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrity(DataIntegrityViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes");
    }

    /**
     * Traduce los errores de validación de un DTO en un 400 con el mapa {@code errors}
     * (nombre del campo y mensaje de error).
     *
     * @param ex excepción lanzada al fallar la validación de la petición
     * @return el detalle del problema con los errores por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Datos no válidos");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }
}
