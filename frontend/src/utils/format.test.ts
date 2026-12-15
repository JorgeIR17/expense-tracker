/**
 * Pruebas unitarias de las utilidades de formato.
 *
 * @packageDocumentation
 */

import { describe, expect, it } from 'vitest';
import { formatCurrency, formatDate, monthRange, toISODate } from './format';

describe('format utils', () => {
  it('formatea importes en euros', () => {
    // Intl usa espacios no separables: los normalizamos para comparar
    expect(formatCurrency(12.5).replace(/\s/g, ' ')).toBe('12,50 €');
  });

  it('formatea fechas ISO sin desfases de zona horaria', () => {
    expect(formatDate('2024-03-15')).toBe('15/03/2024');
  });

  it('usa la fecha local en toISODate', () => {
    expect(toISODate(new Date(2024, 0, 5))).toBe('2024-01-05');
  });

  it('calcula el rango de un mes, incluidos los bisiestos', () => {
    expect(monthRange('2024-02')).toEqual({ from: '2024-02-01', to: '2024-02-29' });
    expect(monthRange('2023-02')).toEqual({ from: '2023-02-01', to: '2023-02-28' });
    expect(monthRange('2024-12')).toEqual({ from: '2024-12-01', to: '2024-12-31' });
  });
});
