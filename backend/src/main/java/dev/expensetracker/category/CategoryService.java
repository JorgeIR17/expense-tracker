package dev.expensetracker.category;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.expensetracker.category.CategoryDtos.CategoryRequest;
import dev.expensetracker.category.CategoryDtos.CategoryResponse;
import dev.expensetracker.common.ApiException;
import dev.expensetracker.expense.ExpenseRepository;
import dev.expensetracker.user.UserRepository;

/**
 * Lógica de negocio de las categorías.
 *
 * Todas las operaciones se limitan a las categorías del usuario autenticado.
 */
@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final ExpenseRepository expenses;
    private final UserRepository users;

    /**
     * Crea el servicio con sus dependencias.
     *
     * @param categories repositorio de categorías
     * @param expenses repositorio de gastos (para comprobar si una categoría está en uso)
     * @param users repositorio de usuarios
     */
    public CategoryService(CategoryRepository categories, ExpenseRepository expenses, UserRepository users) {
        this.categories = categories;
        this.expenses = expenses;
        this.users = users;
    }

    /**
     * Lista las categorías de un usuario.
     *
     * @param userId usuario autenticado
     * @return sus categorías ordenadas por nombre
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> list(Long userId) {
        return categories.findByUserIdOrderByNameAsc(userId).stream().map(CategoryResponse::from).toList();
    }

    /**
     * Crea una categoría.
     *
     * @param userId usuario autenticado
     * @param request nombre y color
     * @return la categoría creada
     * @throws dev.expensetracker.common.ApiException con estado 409 si el nombre ya existe
     */
    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        Category category = new Category(users.getReferenceById(userId), name, request.color());
        return CategoryResponse.from(categories.save(category));
    }

    /**
     * Modifica el nombre y el color de una categoría.
     *
     * @param userId usuario autenticado
     * @param id identificador de la categoría
     * @param request nuevos datos
     * @return la categoría actualizada
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe, o 409 si el nuevo nombre ya está en uso
     */
    @Transactional
    public CategoryResponse update(Long userId, Long id, CategoryRequest request) {
        Category category = find(userId, id);
        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name)
                && categories.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        category.setName(name);
        category.setColor(request.color());
        return CategoryResponse.from(category);
    }

    /**
     * Borra una categoría que no tenga gastos asociados.
     *
     * @param userId usuario autenticado
     * @param id identificador de la categoría
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe, o 409 si tiene gastos
     */
    @Transactional
    public void delete(Long userId, Long id) {
        Category category = find(userId, id);
        if (expenses.existsByCategoryId(id)) {
            throw ApiException.conflict("No se puede borrar una categoría que tiene gastos asociados");
        }
        categories.delete(category);
    }

    /**
     * Busca una categoría del usuario o falla si no existe.
     *
     * @param userId usuario autenticado
     * @param id identificador de la categoría
     * @return la categoría encontrada
     * @throws dev.expensetracker.common.ApiException con estado 404 si no existe o es de otro usuario
     */
    private Category find(Long userId, Long id) {
        return categories.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Categoría no encontrada"));
    }
}
