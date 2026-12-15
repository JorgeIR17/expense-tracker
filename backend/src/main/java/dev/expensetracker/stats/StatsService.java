package dev.expensetracker.stats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.expensetracker.common.ApiException;
import dev.expensetracker.expense.ExpenseRepository;

/** Cálculo de estadísticas agregadas sobre los gastos de un usuario. */
@Service
public class StatsService {

    private final ExpenseRepository expenses;

    /** @param expenses repositorio de gastos */
    public StatsService(ExpenseRepository expenses) {
        this.expenses = expenses;
    }

    /**
     * Calcula el total gastado por categoría en un rango de fechas.
     *
     * Si no se indica el rango, se usa el mes en curso.
     *
     * @param userId usuario autenticado
     * @param from fecha inicial (incluida), o {@code null} para el primer día del mes actual
     * @param to fecha final (incluida), o {@code null} para el último día del mes actual
     * @return un total por categoría, de mayor a menor
     * @throws dev.expensetracker.common.ApiException con estado 400 si {@code from} es posterior a {@code to}
     */
    @Transactional(readOnly = true)
    public List<CategoryTotalResponse> byCategory(Long userId, LocalDate from, LocalDate to) {
        LocalDate today = LocalDate.now();
        LocalDate start = from != null ? from : today.withDayOfMonth(1);
        LocalDate end = to != null ? to : today.withDayOfMonth(today.lengthOfMonth());
        if (start.isAfter(end)) {
            throw ApiException.badRequest("'from' no puede ser posterior a 'to'");
        }
        return expenses.totalsByCategory(userId, start, end);
    }

    /**
     * Calcula el total gastado en cada mes de un año.
     *
     * Devuelve siempre 12 elementos; los meses sin gastos tienen total 0.
     *
     * @param userId usuario autenticado
     * @param year año a consultar, o {@code null} para el año actual
     * @return los 12 totales mensuales, de enero a diciembre
     */
    @Transactional(readOnly = true)
    public List<MonthlyTotalResponse> monthly(Long userId, Integer year) {
        int y = year != null ? year : LocalDate.now().getYear();
        Map<Integer, BigDecimal> byMonth = new HashMap<>();
        expenses.totalsByMonth(userId, y).forEach(m -> byMonth.put(m.month(), m.total()));
        return IntStream.rangeClosed(1, 12)
                .mapToObj(m -> new MonthlyTotalResponse(m, byMonth.getOrDefault(m, BigDecimal.ZERO)))
                .toList();
    }
}
