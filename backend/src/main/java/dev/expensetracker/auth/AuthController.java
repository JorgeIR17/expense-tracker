package dev.expensetracker.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dev.expensetracker.auth.AuthDtos.AuthResponse;
import dev.expensetracker.auth.AuthDtos.LoginRequest;
import dev.expensetracker.auth.AuthDtos.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;

/** Endpoints públicos de registro e inicio de sesión. */
@RestController
@RequestMapping("/api/auth")
@SecurityRequirements // endpoints públicos: sin candado en Swagger
public class AuthController {

    private final AuthService authService;

    /** @param authService servicio con la lógica de autenticación */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registra un usuario nuevo y devuelve su token.
     *
     * @param request datos de registro validados
     * @return el token y los datos básicos del usuario creado
     */
    @Operation(summary = "Registra un usuario y devuelve un token JWT")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * Comprueba las credenciales y devuelve un token.
     *
     * @param request email y contraseña
     * @return el token y los datos básicos del usuario
     */
    @Operation(summary = "Inicia sesión y devuelve un token JWT")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
