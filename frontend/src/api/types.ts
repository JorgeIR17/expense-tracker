/**
 * Tipos TypeScript que reflejan los DTOs de la API REST del backend.
 *
 * @packageDocumentation
 */

/** Respuesta de registro e inicio de sesión. */
export interface AuthResponse {
  /** Token JWT que se envía en la cabecera `Authorization: Bearer ...`. */
  token: string;
  /** Nombre del usuario. */
  name: string;
  /** Email del usuario. */
  email: string;
}

/** Categoría de gastos del usuario. */
export interface Category {
  /** Identificador único. */
  id: number;
  /** Nombre, único para cada usuario. */
  name: string;
  /** Color en formato `#RRGGBB`. */
  color: string;
}

/** Datos para crear o editar una categoría. */
export interface CategoryInput {
  /** Nombre (máximo 50 caracteres). */
  name: string;
  /** Color en formato `#RRGGBB`. */
  color: string;
}

/** Gasto devuelto por la API, con los datos de su categoría incluidos. */
export interface Expense {
  /** Identificador único. */
  id: number;
  /** Descripción breve del gasto. */
  description: string;
  /** Importe en euros. */
  amount: number;
  /** Fecha ISO (`YYYY-MM-DD`). */
  date: string;
  /** Identificador de la categoría. */
  categoryId: number;
  /** Nombre de la categoría. */
  categoryName: string;
  /** Color de la categoría (`#RRGGBB`). */
  categoryColor: string;
}

/** Datos para crear o editar un gasto. */
export interface ExpenseInput {
  /** Descripción breve (máximo 200 caracteres). */
  description: string;
  /** Importe mayor que 0, con dos decimales como máximo. */
  amount: number;
  /** Fecha ISO (`YYYY-MM-DD`). */
  date: string;
  /** Identificador de una categoría del usuario. */
  categoryId: number;
}

/**
 * Página de resultados paginados.
 *
 * @typeParam T - tipo de los elementos de la página
 */
export interface Page<T> {
  /** Elementos de la página actual. */
  content: T[];
  /** Información de paginación. */
  page: {
    /** Elementos por página. */
    size: number;
    /** Número de página actual (empieza en 0). */
    number: number;
    /** Total de elementos que cumplen el filtro. */
    totalElements: number;
    /** Total de páginas. */
    totalPages: number;
  };
}

/** Total gastado en una categoría durante un periodo. */
export interface CategoryTotal {
  /** Identificador de la categoría. */
  categoryId: number;
  /** Nombre de la categoría. */
  categoryName: string;
  /** Color de la categoría (`#RRGGBB`). */
  color: string;
  /** Suma de los gastos de la categoría. */
  total: number;
}

/** Total gastado en un mes. */
export interface MonthlyTotal {
  /** Número de mes (1 = enero ... 12 = diciembre). */
  month: number;
  /** Suma de los gastos del mes. */
  total: number;
}

/** Filtros opcionales del listado de gastos. */
export interface ExpenseFilters {
  /** Fecha mínima (incluida), formato `YYYY-MM-DD`. */
  from?: string;
  /** Fecha máxima (incluida), formato `YYYY-MM-DD`. */
  to?: string;
  /** Identificador de la categoría a filtrar. */
  categoryId?: number;
  /** Número de página, empezando en 0. */
  page?: number;
  /** Elementos por página. */
  size?: number;
}
