/**
 * Formulario para crear o editar un gasto.
 *
 * @packageDocumentation
 */

import { useState, type FormEvent } from 'react';
import { errorMessage } from '../api/client';
import type { Category, Expense, ExpenseInput } from '../api/types';
import { toISODate } from '../utils/format';

/** Propiedades de {@link ExpenseForm}. */
export interface Props {
  /** Categorías entre las que se puede elegir. */
  categories: Category[];
  /** Si se indica, el formulario edita ese gasto; si no, crea uno nuevo. */
  expense?: Expense;
  /** Se invoca con los datos validados; si lanza un error, el formulario lo muestra. */
  onSubmit: (data: ExpenseInput) => Promise<void>;
  /** Se invoca al pulsar Cancelar. */
  onCancel: () => void;
}

/**
 * Valida el importe y la categoría en el cliente y delega el guardado en `onSubmit`.
 *
 * @param props - categorías, gasto a editar (opcional) y callbacks
 */
export default function ExpenseForm({ categories, expense, onSubmit, onCancel }: Props) {
  const [description, setDescription] = useState(expense?.description ?? '');
  const [amount, setAmount] = useState(expense ? String(expense.amount) : '');
  const [date, setDate] = useState(expense?.date ?? toISODate(new Date()));
  const [categoryId, setCategoryId] = useState<number | ''>(expense?.categoryId ?? categories[0]?.id ?? '');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  /**
   * Valida los datos, los convierte y llama a `onSubmit`.
   *
   * @param e - evento de envío del formulario
   */
  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const parsed = Number(amount.replace(',', '.'));
    if (!Number.isFinite(parsed) || parsed <= 0) {
      setError('Introduce un importe válido mayor que 0');
      return;
    }
    if (categoryId === '') {
      setError('Selecciona una categoría');
      return;
    }
    setBusy(true);
    setError(null);
    try {
      await onSubmit({ description: description.trim(), amount: parsed, date, categoryId });
    } catch (err) {
      setError(errorMessage(err));
      setBusy(false);
    }
  }

  return (
    <form className="card form-grid" onSubmit={handleSubmit}>
      <h2>{expense ? 'Editar gasto' : 'Nuevo gasto'}</h2>
      <label>
        Descripción
        <input value={description} onChange={(e) => setDescription(e.target.value)} required maxLength={200} />
      </label>
      <label>
        Importe (€)
        <input inputMode="decimal" value={amount} onChange={(e) => setAmount(e.target.value)} required />
      </label>
      <label>
        Fecha
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
      </label>
      <label>
        Categoría
        <select value={categoryId} onChange={(e) => setCategoryId(Number(e.target.value))} required>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </select>
      </label>

      {error && <p className="error" role="alert">{error}</p>}

      <div className="actions">
        <button type="button" className="btn btn-ghost" onClick={onCancel}>Cancelar</button>
        <button className="btn btn-primary" disabled={busy}>Guardar</button>
      </div>
    </form>
  );
}
