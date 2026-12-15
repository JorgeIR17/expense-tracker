package dev.expensetracker.common;

import org.springframework.http.HttpStatus;

/**
 * Error de negocio que se traduce directamente en una respuesta HTTP.
 *
 * Lo captura {@link GlobalExceptionHandler}, que lo convierte en un cuerpo
 * {@code application/problem+json} con el estado y el mensaje indicados.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    /**
     * Crea la excepción.
     *
     * @param status estado HTTP que se devolverá al cliente
     * @param message descripción del error (se envía en el campo {@code detail})
     */
    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /** @return el estado HTTP asociado al error */
    public HttpStatus getStatus() {
        return status;
    }

    /**
     * Crea un error 404 (recurso no encontrado).
     *
     * @param message descripción del error
     * @return la excepción lista para lanzar
     */
    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    /**
     * Crea un error 409 (conflicto con el estado actual de los datos).
     *
     * @param message descripción del error
     * @return la excepción lista para lanzar
     */
    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }

    /**
     * Crea un error 400 (petición incorrecta).
     *
     * @param message descripción del error
     * @return la excepción lista para lanzar
     */
    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
