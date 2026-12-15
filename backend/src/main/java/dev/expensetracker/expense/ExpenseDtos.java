package dev.expensetracker.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Objetos de transferencia (DTO) de gastos. */
public final class ExpenseDtos {

    /** Clase de utilidad: no se instancia. */
    private ExpenseDtos() {
    }

    /**
     * Datos para crear o editar un gasto.
     *
     * @param description descripción breve (máximo 200 caracteres)
     * @param amount importe mayor que 0, con dos decimales como máximo
     * @param date fecha del gasto
     * @param categoryId identificador de una categoría del usuario
     */
    public record ExpenseRequest(
            @NotBlank(message = "La descripción es obligatoria")
            @Size(max = 200, message = "Máximo 200 caracteres")
            String description,

            @NotNull(message = "El importe es obligatorio")
            @DecimalMin(value = "0.01", message = "El importe debe ser mayor que 0")
            @Digits(integer = 10, fraction = 2, message = "Importe no válido (máx. 2 decimales)")
            BigDecimal amount,

            @NotNull(message = "La fecha es obligatoria")
            LocalDate date,

            @NotNull(message = "La categoría es obligatoria")
            Long categoryId) {
    }

    /**
     * Gasto devuelto por la API, con los datos de su categoría incluidos.
     *
     * @param id identificador del gasto
     * @param description descripción
     * @param amount importe
     * @param date fecha del gasto
     * @param categoryId identificador de la categoría
     * @param categoryName nombre de la categoría
     * @param categoryColor color de la categoría en formato {@code #RRGGBB}
     */
    public record ExpenseResponse(Long id, String description, BigDecimal amount, LocalDate date,
                                  Long categoryId, String categoryName, String categoryColor) {

        /**
         * Convierte una entidad en su representación de API.
         *
         * @param e gasto a convertir (con su categoría ya cargada)
         * @return el DTO correspondiente
         */
        static ExpenseResponse from(Expense e) {
            return new ExpenseResponse(e.getId(), e.getDescription(), e.getAmount(), e.getExpenseDate(),
                    e.getCategory().getId(), e.getCategory().getName(), e.getCategory().getColor());
        }
    }
}
