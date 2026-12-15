package dev.expensetracker.stats;

import java.math.BigDecimal;

/**
 * Total gastado en un mes.
 *
 * @param month número de mes (1 = enero ... 12 = diciembre)
 * @param total suma de los gastos del mes
 */
public record MonthlyTotalResponse(Integer month, BigDecimal total) {
}
