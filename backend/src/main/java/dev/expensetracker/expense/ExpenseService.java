package dev.expensetracker.expense;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.expensetracker.category.Category;
import dev.expensetracker.category.CategoryRepository;
import dev.expensetracker.common.ApiException;
import dev.expensetracker.expense.ExpenseDtos.ExpenseRequest;
import dev.expensetracker.expense.ExpenseDtos.ExpenseResponse;
import dev.expensetracker.user.UserRepository;

/**
 * Lógica de negocio de los gastos.
 *
 * Todas las operaciones se limitan a los datos del usuario autenticado.
 */
@Service
public class ExpenseService {

    private final ExpenseRepository expenses;
    private final CategoryRepository categories;
    private final UserRepository users;

    /**
     * Crea el servicio con sus dependencias.
     *
     * @param expenses repositorio de gastos
     * @param categories repositorio de categorías
     * @param users repositorio de usuarios
     */
    public ExpenseService(ExpenseRepository expenses, CategoryRepository categories, UserRepository users) {
        this.expenses = expenses;
        this.categories = categories;
        this.users = users;
    }

    /**
     * Lista los gastos de un usuario aplicando filtros opcionales.
     *
     * @param userId usuario autenticado
     * @param from fecha mínima (incluida), o {@code null}
     * @param to fecha máxima (incluida), o {@code null}
     * @param categoryId categoría a filtrar, o {@code null}
     * @param pageable paginación y orden
     * @return la página de gastos que cumple los filtros
     */
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> list(Long userId, LocalDate from, LocalDate to, Long categoryId,
                                      Pageable pageable) {
        Specification<Expense> spec = Specification.where(ExpenseSpecs.belongsTo(userId))
                .and(ExpenseSpecs.from(from))
                .and(ExpenseSpecs.to(to))
                .and(ExpenseSpecs.inCategory(categoryId));
        return expenses.findAll(spec, pageable).map(ExpenseResponse::from);
    }

    /**
     * Obtiene un gasto concreto.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @return el gasto
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe o es de otro usuario
     */
    @Transactional(readOnly = true)
    public ExpenseResponse get(Long userId, Long id) {
        return ExpenseResponse.from(find(userId, id));
    }

    /**
     * Registra un gasto nuevo.
     *
     * @param userId usuario autenticado
     * @param request datos del gasto
     * @return el gasto creado
     * @throws dev.expensetracker.common.ApiException con estado 400 si la categoría no existe o no es del usuario
     */
    @Transactional
    public ExpenseResponse create(Long userId, ExpenseRequest request) {
        Category category = findCategory(userId, request.categoryId());
        Expense expense = new Expense(users.getReferenceById(userId), category,
                request.description().trim(), request.amount(), request.date());
        return ExpenseResponse.from(expenses.save(expense));
    }

    /**
     * Modifica un gasto existente.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @param request nuevos datos
     * @return el gasto actualizado
     * @throws dev.expensetracker.common.ApiException con estado 404 si el gasto no existe, o 400 si la categoría no es válida
     */
    @Transactional
    public ExpenseResponse update(Long userId, Long id, ExpenseRequest request) {
        Expense expense = find(userId, id);
        expense.update(findCategory(userId, request.categoryId()), request.description().trim(),
                request.amount(), request.date());
        return ExpenseResponse.from(expense);
    }

    /**
     * Borra un gasto.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe o es de otro usuario
     */
    @Transactional
    public void delete(Long userId, Long id) {
        expenses.delete(find(userId, id));
    }

    /**
     * Busca un gasto del usuario o falla si no existe.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @return el gasto encontrado
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe o es de otro usuario
     */
    private Expense find(Long userId, Long id) {
        return expenses.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Gasto no encontrado"));
    }

    /**
     * Busca una categoría del usuario para asignarla a un gasto.
     *
     * @param userId usuario autenticado
     * @param categoryId identificador de la categoría
     * @return la categoría encontrada
     * @throws dev.expensetracker.common.ApiException con estado 400 si no existe o es de otro usuario
     */
    private Category findCategory(Long userId, Long categoryId) {
        return categories.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> ApiException.badRequest("La categoría no existe"));
    }
}
