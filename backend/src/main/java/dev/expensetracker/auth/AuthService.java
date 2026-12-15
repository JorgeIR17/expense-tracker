package dev.expensetracker.auth;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.expensetracker.auth.AuthDtos.AuthResponse;
import dev.expensetracker.auth.AuthDtos.LoginRequest;
import dev.expensetracker.auth.AuthDtos.RegisterRequest;
import dev.expensetracker.category.Category;
import dev.expensetracker.category.CategoryRepository;
import dev.expensetracker.common.ApiException;
import dev.expensetracker.security.JwtService;
import dev.expensetracker.user.User;
import dev.expensetracker.user.UserRepository;

/** Lógica de registro e inicio de sesión de usuarios. */
@Service
public class AuthService {

    /**
     * Categoría que se crea automáticamente para cada usuario nuevo.
     *
     * @param name nombre de la categoría
     * @param color color en formato {@code #RRGGBB}
     */
    private record DefaultCategory(String name, String color) {
    }

    /** Categorías con las que se inicializa la cuenta de cada usuario nuevo. */
    private static final List<DefaultCategory> DEFAULT_CATEGORIES = List.of(
            new DefaultCategory("Alimentación", "#16a34a"),
            new DefaultCategory("Transporte", "#2563eb"),
            new DefaultCategory("Hogar", "#d97706"),
            new DefaultCategory("Ocio", "#9333ea"),
            new DefaultCategory("Salud", "#dc2626"));

    private final UserRepository users;
    private final CategoryRepository categories;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Crea el servicio con sus dependencias.
     *
     * @param users repositorio de usuarios
     * @param categories repositorio de categorías
     * @param passwordEncoder codificador de contraseñas
     * @param jwtService generador de tokens
     */
    public AuthService(UserRepository users, CategoryRepository categories,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.categories = categories;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Crea una cuenta, le asigna las categorías por defecto y genera su token.
     *
     * @param request datos de registro
     * @return el token y los datos básicos del usuario
     * @throws dev.expensetracker.common.ApiException con estado 409 si el email ya está registrado
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("Ya existe una cuenta con ese email");
        }
        User user = users.save(new User(email, passwordEncoder.encode(request.password()), request.name().trim()));
        DEFAULT_CATEGORIES.forEach(c -> categories.save(new Category(user, c.name(), c.color())));
        return toResponse(user);
    }

    /**
     * Autentica a un usuario por email y contraseña.
     *
     * @param request credenciales
     * @return el token y los datos básicos del usuario
     * @throws dev.expensetracker.common.ApiException con estado 401 si las credenciales son incorrectas
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        return toResponse(user);
    }

    /**
     * Construye la respuesta de autenticación con un token recién generado.
     *
     * @param user usuario autenticado
     * @return la respuesta con token, nombre y email
     */
    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user.getId(), user.getEmail()),
                user.getName(), user.getEmail());
    }

    /**
     * Normaliza un email (sin espacios y en minúsculas) para comparar y almacenar de forma consistente.
     *
     * @param email email tal como lo escribió el usuario
     * @return el email normalizado
     */
    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
