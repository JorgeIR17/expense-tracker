package dev.expensetracker.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de usuarios. */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca un usuario por su email.
     *
     * @param email email ya normalizado (minúsculas y sin espacios)
     * @return el usuario, o vacío si no existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Indica si ya existe una cuenta con ese email.
     *
     * @param email email ya normalizado
     * @return {@code true} si el email está en uso
     */
    boolean existsByEmail(String email);
}
