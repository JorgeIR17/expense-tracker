package dev.expensetracker.expense;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

/** Filtros combinables para el listado de gastos. Un filtro nulo no restringe nada. */
final class ExpenseSpecs {

    /** Clase de utilidad: no se instancia. */
    private ExpenseSpecs() {
    }

    /**
     * Restringe los gastos a los de un usuario.
     *
     * @param userId identificador del propietario
     * @return la especificación del filtro
     */
    static Specification<Expense> belongsTo(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    /**
     * Filtra los gastos con fecha igual o posterior a la indicada.
     *
     * @param from fecha mínima (incluida), o {@code null} para no filtrar
     * @return la especificación del filtro
     */
    static Specification<Expense> from(LocalDate from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("expenseDate"), from);
    }

    /**
     * Filtra los gastos con fecha igual o anterior a la indicada.
     *
     * @param to fecha máxima (incluida), o {@code null} para no filtrar
     * @return la especificación del filtro
     */
    static Specification<Expense> to(LocalDate to) {
        return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("expenseDate"), to);
    }

    /**
     * Filtra los gastos de una categoría.
     *
     * @param categoryId identificador de la categoría, o {@code null} para no filtrar
     * @return la especificación del filtro
     */
    static Specification<Expense> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }
}
