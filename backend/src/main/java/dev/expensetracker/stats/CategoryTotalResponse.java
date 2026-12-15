package dev.expensetracker.stats;

import java.math.BigDecimal;

/**
 * Total gastado en una categoría durante un periodo.
 *
 * @param categoryId identificador de la categoría
 * @param categoryName nombre de la categoría
 * @param color color de la categoría en formato {@code #RRGGBB}
 * @param total suma de los gastos de la categoría
 */
public record CategoryTotalResponse(Long categoryId, String categoryName, String color, BigDecimal total) {
}
