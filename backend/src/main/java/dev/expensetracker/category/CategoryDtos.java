package dev.expensetracker.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objetos de transferencia (DTO) de categorías. */
public final class CategoryDtos {

    /** Clase de utilidad: no se instancia. */
    private CategoryDtos() {
    }

    /**
     * Datos para crear o editar una categoría.
     *
     * @param name nombre (máximo 50 caracteres)
     * @param color color en formato {@code #RRGGBB}
     */
    public record CategoryRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "Máximo 50 caracteres")
            String name,

            @NotBlank(message = "El color es obligatorio")
            @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Formato de color no válido (#RRGGBB)")
            String color) {
    }

    /**
     * Categoría devuelta por la API.
     *
     * @param id identificador de la categoría
     * @param name nombre
     * @param color color en formato {@code #RRGGBB}
     */
    public record CategoryResponse(Long id, String name, String color) {

        /**
         * Convierte una entidad en su representación de API.
         *
         * @param c categoría a convertir
         * @return el DTO correspondiente
         */
        static CategoryResponse from(Category c) {
            return new CategoryResponse(c.getId(), c.getName(), c.getColor());
        }
    }
}
