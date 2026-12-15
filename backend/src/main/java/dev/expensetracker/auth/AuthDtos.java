package dev.expensetracker.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Objetos de transferencia (DTO) de autenticación. */
public final class AuthDtos {

    /** Clase de utilidad: no se instancia. */
    private AuthDtos() {
    }

    /**
     * Datos para crear una cuenta.
     *
     * @param name nombre para mostrar (máximo 100 caracteres)
     * @param email email de la cuenta, único en el sistema
     * @param password contraseña en claro (8 a 72 caracteres; 72 es el límite de BCrypt)
     */
    public record RegisterRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "Máximo 100 caracteres")
            String name,

            @NotBlank(message = "El email es obligatorio")
            @Email(message = "Email no válido")
            @Size(max = 255)
            String email,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
            String password) {
    }

    /**
     * Credenciales para iniciar sesión.
     *
     * @param email email de la cuenta
     * @param password contraseña en claro
     */
    public record LoginRequest(
            @NotBlank(message = "El email es obligatorio") String email,
            @NotBlank(message = "La contraseña es obligatoria") String password) {
    }

    /**
     * Respuesta de registro e inicio de sesión.
     *
     * @param token token JWT que el cliente enviará en la cabecera {@code Authorization}
     * @param name nombre del usuario
     * @param email email del usuario
     */
    public record AuthResponse(String token, String name, String email) {
    }
}
