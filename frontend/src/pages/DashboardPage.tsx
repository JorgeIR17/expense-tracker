/**
 * Página de resumen: gráficos del reparto mensual por categoría y de la evolución anual.
 *
 * @packageDocumentation
 */

import { useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { api, errorMessage } from '../api/client';
import type { CategoryTotal, MonthlyTotal } from '../api/types';
import { currentYearMonth, formatCurrency, MONTH_LABELS, monthRange } from '../utils/format';

/**
 * Muestra el total del mes seleccionado, su reparto por categoría (anillo)
 * y el gasto de cada mes del año (barras).
 */
export default function DashboardPage() {
  const [yearMonth, setYearMonth] = useState(currentYearMonth());
  const [byCategory, setByCategory] = useState<CategoryTotal[]>([]);
  const [monthly, setMonthly] = useState<MonthlyTotal[]>([]);
  const [error, setError] = useState<string | null>(null);

  const year = Number(yearMonth.slice(0, 4));

  useEffect(() => {
    // Recarga el reparto por categoría cada vez que cambia el mes seleccionado
    const { from, to } = monthRange(yearMonth);
    api.stats.byCategory(from, to).then(setByCategory).catch((err) => setError(errorMessage(err)));
  }, [yearMonth]);

  useEffect(() => {
    // Recarga la evolución anual cuando cambia el año
    api.stats.monthly(year).then(setMonthly).catch((err) => setError(errorMessage(err)));
  }, [year]);

  // Total del mes = suma de los totales de cada categoría
  const monthTotal = byCategory.reduce((sum, c) => sum + c.total, 0);
  // Adapta los datos de la API al formato de Recharts (etiqueta de mes + total)
  const monthlyData = monthly.map((m) => ({ name: MONTH_LABELS[m.month - 1], total: m.total }));

  return (
    <>
      <div className="page-header">
        <h1>Resumen</h1>
        <label className="inline">
          Mes
          <input type="month" value={yearMonth} onChange={(e) => e.target.value && setYearMonth(e.target.value)} />
        </label>
      </div>

      {error && <p className="error" role="alert">{error}</p>}

      <div className="grid-2">
        <section className="card">
          <h2>Gastado este mes</h2>
          <p className="big-number">{formatCurrency(monthTotal)}</p>
          {byCategory.length === 0 ? (
            <p className="muted">No hay gastos en este mes.</p>
          ) : (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={byCategory} dataKey="total" nameKey="categoryName" innerRadius={55} outerRadius={95}>
                  {byCategory.map((c) => (
                    <Cell key={c.categoryId} fill={c.color} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => formatCurrency(Number(value))} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          )}
        </section>

        <section className="card">
          <h2>Evolución {year}</h2>
          <ResponsiveContainer width="100%" height={320}>
            <BarChart data={monthlyData}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} />
              <XAxis dataKey="name" />
              <YAxis tickFormatter={(v) => `${v}€`} width={60} />
              <Tooltip formatter={(value) => formatCurrency(Number(value))} />
              <Bar dataKey="total" name="Gastos" fill="#2563eb" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </section>
      </div>
    </>
  );
}
