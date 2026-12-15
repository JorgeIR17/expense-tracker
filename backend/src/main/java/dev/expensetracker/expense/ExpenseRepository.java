package dev.expensetracker.expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.expensetracker.stats.CategoryTotalResponse;
import dev.expensetracker.stats.MonthlyTotalResponse;

/**
 * Acceso a datos de gastos: consultas con filtros dinámicos ({@link Specification})
 * y consultas agregadas para las estadísticas.
 */
public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    /**
     * Lista gastos aplicando los filtros indicados, cargando la categoría en la misma consulta
     * para evitar el problema de las N+1 consultas.
     *
     * @param spec filtros combinados (ver {@code ExpenseSpecs})
     * @param pageable paginación y orden
     * @return la página de gastos que cumple los filtros
     */
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Expense> findAll(Specification<Expense> spec, Pageable pageable);

    /**
     * Busca un gasto concreto de un usuario, garantizando que le pertenece.
     *
     * @param id identificador del gasto
     * @param userId identificador del propietario
     * @return el gasto, o vacío si no existe o pertenece a otro usuario
     */
    @EntityGraph(attributePaths = "category")
    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    /**
     * Indica si una categoría tiene gastos asociados.
     *
     * @param categoryId identificador de la categoría
     * @return {@code true} si existe al menos un gasto en esa categoría
     */
    boolean existsByCategoryId(Long categoryId);

    /**
     * Suma los gastos de un usuario agrupados por categoría dentro de un rango de fechas.
     *
     * @param userId identificador del usuario
     * @param from fecha inicial (incluida)
     * @param to fecha final (incluida)
     * @return un total por categoría, de mayor a menor importe
     */
    @Query("""
            select new dev.expensetracker.stats.CategoryTotalResponse(c.id, c.name, c.color, sum(e.amount))
            from Expense e join e.category c
            where e.user.id = :userId and e.expenseDate between :from and :to
            group by c.id, c.name, c.color
            order by sum(e.amount) desc
            """)
    List<CategoryTotalResponse> totalsByCategory(@Param("userId") Long userId,
                                                 @Param("from") LocalDate from,
                                                 @Param("to") LocalDate to);

    /**
     * Suma los gastos de un usuario agrupados por mes dentro de un año.
     *
     * @param userId identificador del usuario
     * @param year año natural a consultar
     * @return un total por cada mes que tenga gastos (los meses vacíos no aparecen)
     */
    @Query("""
            select new dev.expensetracker.stats.MonthlyTotalResponse(month(e.expenseDate), sum(e.amount))
            from Expense e
            where e.user.id = :userId and year(e.expenseDate) = :year
            group by month(e.expenseDate)
            order by month(e.expenseDate)
            """)
    List<MonthlyTotalResponse> totalsByMonth(@Param("userId") Long userId, @Param("year") int year);
}
