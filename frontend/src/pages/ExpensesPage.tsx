/**
 * Página de gastos: listado paginado con filtros, alta, edición y borrado.
 *
 * @packageDocumentation
 */

import { useCallback, useEffect, useState } from 'react';
import { api, errorMessage } from '../api/client';
import type { Category, Expense, ExpenseInput, Page } from '../api/types';
import ExpenseForm from '../components/ExpenseForm';
import { formatCurrency, formatDate } from '../utils/format';

/** Número de gastos por página. */
const PAGE_SIZE = 10;

/** Muestra la tabla de gastos con filtros por fecha y categoría, y el formulario de alta y edición. */
export default function ExpensesPage() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [data, setData] = useState<Page<Expense> | null>(null);
  const [filters, setFilters] = useState({ from: '', to: '', categoryId: '' });
  const [pageNumber, setPageNumber] = useState(0);
  const [editing, setEditing] = useState<Expense | 'new' | null>(null);
  const [error, setError] = useState<string | null>(null);

  /** Carga la página actual de gastos aplicando los filtros. */
  const load = useCallback(async () => {
    try {
      const result = await api.expenses.list({
        from: filters.from || undefined,
        to: filters.to || undefined,
        categoryId: filters.categoryId ? Number(filters.categoryId) : undefined,
        page: pageNumber,
        size: PAGE_SIZE,
      });
      setData(result);
      setError(null);
    } catch (err) {
      setError(errorMessage(err));
    }
  }, [filters, pageNumber]);

  useEffect(() => {
    // Carga las categorías una sola vez (para el filtro y el formulario)
    api.categories.list().then(setCategories).catch((err) => setError(errorMessage(err)));
  }, []);

  useEffect(() => {
    // Recarga el listado cuando cambian los filtros o la página
    void load();
  }, [load]);

  /**
   * Cambia un filtro y vuelve a la primera página.
   *
   * @param field - filtro a modificar
   * @param value - nuevo valor
   */
  const updateFilter = (field: keyof typeof filters, value: string) => {
    setFilters({ ...filters, [field]: value });
    setPageNumber(0);
  };

  /**
   * Crea o actualiza un gasto según el modo del formulario y recarga el listado.
   *
   * @param input - datos validados del formulario
   */
  async function save(input: ExpenseInput) {
    if (editing && editing !== 'new') await api.expenses.update(editing.id, input);
    else await api.expenses.create(input);
    setEditing(null);
    await load();
  }

  /**
   * Pide confirmación, borra el gasto y recarga el listado.
   *
   * @param expense - gasto a borrar
   */
  async function remove(expense: Expense) {
    if (!window.confirm(`¿Borrar "${expense.description}"?`)) return;
    try {
      await api.expenses.remove(expense.id);
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  const totalPages = data?.page.totalPages ?? 0;

  return (
    <>
      <div className="page-header">
        <h1>Gastos</h1>
        <button className="btn btn-primary" onClick={() => setEditing('new')} disabled={categories.length === 0}>
          + Nuevo gasto
        </button>
      </div>

      {editing && (
        <ExpenseForm
          categories={categories}
          expense={editing === 'new' ? undefined : editing}
          onSubmit={save}
          onCancel={() => setEditing(null)}
        />
      )}

      <div className="card filters">
        <label>
          Desde
          <input type="date" value={filters.from} onChange={(e) => updateFilter('from', e.target.value)} />
        </label>
        <label>
          Hasta
          <input type="date" value={filters.to} onChange={(e) => updateFilter('to', e.target.value)} />
        </label>
        <label>
          Categoría
          <select value={filters.categoryId} onChange={(e) => updateFilter('categoryId', e.target.value)}>
            <option value="">Todas</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </label>
      </div>

      {error && <p className="error" role="alert">{error}</p>}

      <div className="card table-wrapper">
        <table>
          <thead>
            <tr>
              <th>Fecha</th>
              <th>Descripción</th>
              <th>Categoría</th>
              <th className="num">Importe</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.content.map((e) => (
              <tr key={e.id}>
                <td>{formatDate(e.date)}</td>
                <td>{e.description}</td>
                <td>
                  <span className="chip" style={{ background: e.categoryColor }}>{e.categoryName}</span>
                </td>
                <td className="num">{formatCurrency(e.amount)}</td>
                <td className="row-actions">
                  <button className="btn btn-ghost" onClick={() => setEditing(e)}>Editar</button>
                  <button className="btn btn-danger" onClick={() => remove(e)}>Borrar</button>
                </td>
              </tr>
            ))}
            {data && data.content.length === 0 && (
              <tr>
                <td colSpan={5} className="muted center">No hay gastos con estos filtros</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && (
        <div className="pagination">
          <button className="btn btn-ghost" disabled={pageNumber === 0} onClick={() => setPageNumber(pageNumber - 1)}>
            ← Anterior
          </button>
          <span>Página {pageNumber + 1} de {totalPages}</span>
          <button
            className="btn btn-ghost"
            disabled={pageNumber + 1 >= totalPages}
            onClick={() => setPageNumber(pageNumber + 1)}
          >
            Siguiente →
          </button>
        </div>
      )}
    </>
  );
}
