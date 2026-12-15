/**
 * Utilidades puras de formato de importes y fechas.
 *
 * @packageDocumentation
 */

/** Formateador de importes en euros con convenciones españolas. */
const currency = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

/** Etiquetas abreviadas de los meses, de enero (índice 0) a diciembre (índice 11). */
export const MONTH_LABELS = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];

/**
 * Da formato de moneda a un importe.
 *
 * @param amount - importe numérico
 * @returns el importe formateado, por ejemplo `12,50 €`
 */
export function formatCurrency(amount: number): string {
  return currency.format(amount);
}

/**
 * Convierte una fecha ISO en formato `dd/mm/aaaa`.
 *
 * No pasa por `Date` para evitar desfases de zona horaria.
 *
 * @param iso - fecha en formato `YYYY-MM-DD`
 * @returns la fecha como `15/03/2024`
 */
export function formatDate(iso: string): string {
  const [year, month, day] = iso.split('-');
  return `${day}/${month}/${year}`;
}

/**
 * Rellena con un cero a la izquierda hasta tener dos dígitos.
 *
 * @param n - número a formatear
 */
const pad = (n: number) => String(n).padStart(2, '0');

/**
 * Convierte una fecha en `YYYY-MM-DD` usando la zona horaria local
 * (`toISOString` usaría UTC y podría devolver el día anterior).
 *
 * @param date - fecha a convertir
 * @returns la fecha en formato ISO
 */
export function toISODate(date: Date): string {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

/**
 * Calcula el primer y el último día de un mes.
 *
 * @param yearMonth - mes en formato `YYYY-MM`
 * @returns las fechas `from` y `to` en formato `YYYY-MM-DD`
 */
export function monthRange(yearMonth: string): { from: string; to: string } {
  const [year, month] = yearMonth.split('-').map(Number);
  const lastDay = new Date(year, month, 0).getDate();
  return { from: `${year}-${pad(month)}-01`, to: `${year}-${pad(month)}-${pad(lastDay)}` };
}

/** @returns el mes actual en formato `YYYY-MM` */
export function currentYearMonth(): string {
  return toISODate(new Date()).slice(0, 7);
}
