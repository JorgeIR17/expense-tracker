package dev.expensetracker.expense;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dev.expensetracker.expense.ExpenseDtos.ExpenseRequest;
import dev.expensetracker.expense.ExpenseDtos.ExpenseResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/** Endpoints REST para gestionar los gastos del usuario autenticado. */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private static final int MAX_PAGE_SIZE = 100;

    private final ExpenseService service;

    /** @param service servicio con la lógica de gastos */
    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    /**
     * Lista los gastos del usuario, más recientes primero.
     *
     * El tamaño de página se limita a 100 elementos.
     *
     * @param userId usuario autenticado (extraído del token)
     * @param from fecha mínima (incluida), opcional
     * @param to fecha máxima (incluida), opcional
     * @param categoryId categoría a filtrar, opcional
     * @param page número de página, empezando en 0
     * @param size elementos por página
     * @return la página de gastos
     */
    @Operation(summary = "Lista los gastos del usuario (paginado, más recientes primero)")
    @GetMapping
    public Page<ExpenseResponse> list(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "expenseDate", "id"));
        return service.list(userId, from, to, categoryId, pageable);
    }

    /**
     * Obtiene un gasto.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @return el gasto solicitado
     */
    @GetMapping("/{id}")
    public ExpenseResponse get(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return service.get(userId, id);
    }

    /**
     * Registra un gasto.
     *
     * @param userId usuario autenticado
     * @param request datos validados del gasto
     * @return el gasto creado (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@AuthenticationPrincipal Long userId,
                                  @Valid @RequestBody ExpenseRequest request) {
        return service.create(userId, request);
    }

    /**
     * Edita un gasto.
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     * @param request nuevos datos validados
     * @return el gasto actualizado
     */
    @PutMapping("/{id}")
    public ExpenseResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                  @Valid @RequestBody ExpenseRequest request) {
        return service.update(userId, id, request);
    }

    /**
     * Borra un gasto (HTTP 204).
     *
     * @param userId usuario autenticado
     * @param id identificador del gasto
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        service.delete(userId, id);
    }
}
