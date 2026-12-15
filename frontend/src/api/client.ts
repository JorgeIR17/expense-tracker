/**
 * Cliente HTTP de la API REST.
 *
 * Es el único punto por el que el frontend habla con el backend: añade el token JWT,
 * traduce los errores del servidor a {@link ApiError} y expone funciones tipadas por recurso.
 *
 * @packageDocumentation
 */

import type {
  AuthResponse,
  Category,
  CategoryInput,
  CategoryTotal,
  Expense,
  ExpenseFilters,
  ExpenseInput,
  MonthlyTotal,
  Page,
} from './types';

/** Clave de `localStorage` donde se guarda el token JWT. */
const TOKEN_KEY = 'expense-tracker.token';
/**
 * Evento global que se emite cuando el servidor rechaza el token (401),
 * para que la capa de autenticación cierre la sesión.
 */
export const AUTH_EXPIRED_EVENT = 'auth:expired';

/** Acceso al token JWT persistido en `localStorage`. */
export const tokenStore = {
  /**
   * Devuelve el token guardado.
   *
   * @returns el token, o `null` si no hay sesión
   */
  get: () => localStorage.getItem(TOKEN_KEY),
  /**
   * Guarda el token.
   *
   * @param token - token JWT recibido al iniciar sesión
   */
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  /** Elimina el token guardado (cierre de sesión). */
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

/**
 * Error devuelto por la API.
 *
 * Encapsula el estado HTTP, el mensaje del servidor y, si es un error de validación,
 * los mensajes por campo.
 */
export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  /**
   * @param status - código de estado HTTP
   * @param message - descripción del error (campo `detail` del problema)
   * @param fieldErrors - mensajes de validación indexados por nombre de campo
   */
  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

/**
 * Obtiene un mensaje legible para el usuario a partir de cualquier error.
 *
 * @param err - error capturado en un `catch`
 * @returns el primer error de validación, el mensaje de la API o un texto genérico de conexión
 */
export function errorMessage(err: unknown): string {
  if (err instanceof ApiError) {
    const firstField = Object.values(err.fieldErrors)[0];
    return firstField ?? err.message;
  }
  return 'No se pudo conectar con el servidor';
}

/** Parámetros de la query string; los valores vacíos se omiten. */
type Query = Record<string, string | number | undefined | null>;

/** Opciones de una petición HTTP. */
interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  body?: unknown;
  query?: Query;
}

/**
 * Realiza una petición a la API.
 *
 * Añade el token si existe, serializa el cuerpo como JSON y convierte las respuestas de error
 * en {@link ApiError}. Ante un 401 fuera de `/auth` cierra la sesión emitiendo {@link AUTH_EXPIRED_EVENT}.
 *
 * @typeParam T - tipo del cuerpo de la respuesta
 * @param path - ruta relativa a `/api` (por ejemplo `/expenses`)
 * @param options - método, cuerpo y parámetros de query
 * @returns el cuerpo de la respuesta ya interpretado (`undefined` si es un 204)
 * @throws {@link ApiError} si el servidor responde con un estado de error
 */
async function request<T>(path: string, { method = 'GET', body, query }: RequestOptions = {}): Promise<T> {
  const params = new URLSearchParams();
  Object.entries(query ?? {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') params.set(key, String(value));
  });
  const qs = params.toString();

  const headers: Record<string, string> = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const token = tokenStore.get();
  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`/api${path}${qs ? `?${qs}` : ''}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    let message = 'Ha ocurrido un error inesperado';
    let fieldErrors: Record<string, string> = {};
    try {
      const problem = await response.json();
      message = problem.detail ?? message;
      fieldErrors = problem.errors ?? {};
    } catch {
      // cuerpo vacío o no JSON: nos quedamos con el mensaje por defecto
    }
    if (response.status === 401 && !path.startsWith('/auth')) {
      tokenStore.clear();
      window.dispatchEvent(new Event(AUTH_EXPIRED_EVENT));
    }
    throw new ApiError(response.status, message, fieldErrors);
  }

  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

/** Funciones tipadas para cada endpoint de la API, agrupadas por recurso. */
export const api = {
  /**
   * Inicia sesión.
   *
   * @param body - email y contraseña
   * @returns el token y los datos del usuario
   */
  login: (body: { email: string; password: string }) =>
    request<AuthResponse>('/auth/login', { method: 'POST', body }),
  /**
   * Crea una cuenta nueva.
   *
   * @param body - nombre, email y contraseña
   * @returns el token y los datos del usuario
   */
  register: (body: { name: string; email: string; password: string }) =>
    request<AuthResponse>('/auth/register', { method: 'POST', body }),

  /** Operaciones sobre las categorías del usuario. */
  categories: {
    /** Lista las categorías del usuario. */
    list: () => request<Category[]>('/categories'),
    /** Crea una categoría. */
    create: (body: CategoryInput) => request<Category>('/categories', { method: 'POST', body }),
    /** Edita una categoría. */
    update: (id: number, body: CategoryInput) =>
      request<Category>(`/categories/${id}`, { method: 'PUT', body }),
    /** Borra una categoría (falla con 409 si tiene gastos). */
    remove: (id: number) => request<void>(`/categories/${id}`, { method: 'DELETE' }),
  },

  /** Operaciones sobre los gastos del usuario. */
  expenses: {
    /** Lista los gastos con filtros opcionales y paginación. */
    list: (filters: ExpenseFilters = {}) => request<Page<Expense>>('/expenses', { query: { ...filters } }),
    /** Registra un gasto. */
    create: (body: ExpenseInput) => request<Expense>('/expenses', { method: 'POST', body }),
    /** Edita un gasto. */
    update: (id: number, body: ExpenseInput) => request<Expense>(`/expenses/${id}`, { method: 'PUT', body }),
    /** Borra un gasto. */
    remove: (id: number) => request<void>(`/expenses/${id}`, { method: 'DELETE' }),
  },

  /** Estadísticas agregadas de gasto. */
  stats: {
    /**
     * Total gastado por categoría entre dos fechas.
     *
     * @param from - fecha inicial (`YYYY-MM-DD`)
     * @param to - fecha final (`YYYY-MM-DD`)
     */
    byCategory: (from: string, to: string) =>
      request<CategoryTotal[]>('/stats/by-category', { query: { from, to } }),
    /**
     * Total gastado en cada mes de un año.
     *
     * @param year - año a consultar
     */
    monthly: (year: number) => request<MonthlyTotal[]>('/stats/monthly', { query: { year } }),
  },
};
