/**
 * Página de categorías: alta, edición y borrado.
 *
 * @packageDocumentation
 */

import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { api, errorMessage } from '../api/client';
import type { Category } from '../api/types';

/** Color inicial del selector de color. */
const DEFAULT_COLOR = '#2563eb';

/** Lista las categorías del usuario y permite crearlas, renombrarlas, recolorearlas y borrarlas. */
export default function CategoriesPage() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [name, setName] = useState('');
  const [color, setColor] = useState(DEFAULT_COLOR);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  /** Carga las categorías del usuario. */
  const load = useCallback(async () => {
    try {
      setCategories(await api.categories.list());
    } catch (err) {
      setError(errorMessage(err));
    }
  }, []);

  useEffect(() => {
    // Carga inicial de las categorías
    void load();
  }, [load]);

  /** Vuelve el formulario al modo de alta con valores por defecto. */
  function reset() {
    setEditingId(null);
    setName('');
    setColor(DEFAULT_COLOR);
  }

  /**
   * Crea o actualiza la categoría según el modo y recarga la lista.
   *
   * @param e - evento de envío del formulario
   */
  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const body = { name: name.trim(), color };
      if (editingId !== null) await api.categories.update(editingId, body);
      else await api.categories.create(body);
      reset();
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  /**
   * Pide confirmación y borra la categoría (el servidor lo impide si tiene gastos).
   *
   * @param category - categoría a borrar
   */
  async function remove(category: Category) {
    if (!window.confirm(`¿Borrar la categoría "${category.name}"?`)) return;
    setError(null);
    try {
      await api.categories.remove(category.id);
      await load();
    } catch (err) {
      setError(errorMessage(err));
    }
  }

  return (
    <>
      <div className="page-header">
        <h1>Categorías</h1>
      </div>

      <form className="card filters" onSubmit={onSubmit}>
        <label>
          Nombre
          <input value={name} onChange={(e) => setName(e.target.value)} required maxLength={50} />
        </label>
        <label>
          Color
          <input type="color" value={color} onChange={(e) => setColor(e.target.value)} />
        </label>
        <div className="actions">
          {editingId !== null && (
            <button type="button" className="btn btn-ghost" onClick={reset}>Cancelar</button>
          )}
          <button className="btn btn-primary">{editingId !== null ? 'Guardar cambios' : 'Añadir'}</button>
        </div>
      </form>

      {error && <p className="error" role="alert">{error}</p>}

      <div className="card table-wrapper">
        <table>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td><span className="chip" style={{ background: c.color }}>{c.name}</span></td>
                <td className="row-actions">
                  <button
                    className="btn btn-ghost"
                    onClick={() => { setEditingId(c.id); setName(c.name); setColor(c.color); }}
                  >
                    Editar
                  </button>
                  <button className="btn btn-danger" onClick={() => remove(c)}>Borrar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
