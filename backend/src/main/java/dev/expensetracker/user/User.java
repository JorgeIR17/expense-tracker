package dev.expensetracker.user;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuario registrado en la aplicación.
 *
 * La contraseña solo se almacena como hash BCrypt, nunca en claro.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String name;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    /** Constructor sin argumentos exigido por JPA; no debe usarse directamente. */
    protected User() {
    }

    /**
     * Crea un usuario nuevo.
     *
     * @param email email ya normalizado (minúsculas), único en el sistema
     * @param passwordHash hash BCrypt de la contraseña
     * @param name nombre para mostrar
     */
    public User(String email, String passwordHash, String name) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
    }

    /** @return el identificador único del usuario */
    public Long getId() { return id; }
    /** @return el email del usuario */
    public String getEmail() { return email; }
    /** @return el hash BCrypt de la contraseña */
    public String getPasswordHash() { return passwordHash; }
    /** @return el nombre para mostrar */
    public String getName() { return name; }
    /** @return el instante en que se creó la cuenta */
    public Instant getCreatedAt() { return createdAt; }
}
