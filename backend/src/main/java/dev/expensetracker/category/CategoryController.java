package dev.expensetracker.category;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dev.expensetracker.category.CategoryDtos.CategoryRequest;
import dev.expensetracker.category.CategoryDtos.CategoryResponse;
import jakarta.validation.Valid;

/** Endpoints REST para gestionar las categorías del usuario autenticado. */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    /** @param service servicio con la lógica de categorías */
    public CategoryController(CategoryService service) {
        this.service = service;
    }

    /**
     * Lista las categorías del usuario.
     *
     * @param userId usuario autenticado (extraído del token)
     * @return sus categorías
     */
    @GetMapping
    public List<CategoryResponse> list(@AuthenticationPrincipal Long userId) {
        return service.list(userId);
    }

    /**
     * Crea una categoría.
     *
     * @param userId usuario autenticado
     * @param request nombre y color validados
     * @return la categoría creada (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal Long userId,
                                   @Valid @RequestBody CategoryRequest request) {
        return service.create(userId, request);
    }

    /**
     * Edita una categoría.
     *
     * @param userId usuario autenticado
     * @param id identificador de la categoría
     * @param request nuevos datos validados
     * @return la categoría actualizada
     */
    @PutMapping("/{id}")
    public CategoryResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                   @Valid @RequestBody CategoryRequest request) {
        return service.update(userId, id, request);
    }

    /**
     * Borra una categoría (HTTP 204).
     *
     * @param userId usuario autenticado
     * @param id identificador de la categoría
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        service.delete(userId, id);
    }
}
