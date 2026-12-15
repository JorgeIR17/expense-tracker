package dev.expensetracker.category;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de categorías. */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Lista las categorías de un usuario ordenadas alfabéticamente.
     *
     * @param userId identificador del usuario
     * @return sus categorías
     */
    List<Category> findByUserIdOrderByNameAsc(Long userId);

    /**
     * Busca una categoría garantizando que pertenece al usuario.
     *
     * @param id identificador de la categoría
     * @param userId identificador del propietario
     * @return la categoría, o vacío si no existe o es de otro usuario
     */
    Optional<Category> findByIdAndUserId(Long id, Long userId);

    /**
     * Indica si el usuario ya tiene una categoría con ese nombre (sin distinguir mayúsculas).
     *
     * @param userId identificador del usuario
     * @param name nombre a comprobar
     * @return {@code true} si el nombre ya está en uso
     */
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
}
