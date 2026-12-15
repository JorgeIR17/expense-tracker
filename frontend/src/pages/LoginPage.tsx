/**
 * Página de acceso: formulario de inicio de sesión y de registro.
 *
 * @packageDocumentation
 */

import { useState, type FormEvent } from 'react';
import { errorMessage } from '../api/client';
import { useAuth } from '../auth/AuthContext';

/** Alterna entre iniciar sesión y crear una cuenta, y muestra los errores devueltos por la API. */
export default function LoginPage() {
  const { login, register } = useAuth();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  /**
   * Crea el manejador de cambio de un campo del formulario.
   *
   * @param field - nombre del campo que actualizará
   * @returns una función para el evento `onChange` del input
   */
  const set = (field: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm({ ...form, [field]: e.target.value });

  /**
   * Envía el formulario: inicia sesión o registra según el modo activo.
   *
   * @param e - evento de envío del formulario
   */
  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      if (mode === 'login') await login(form.email, form.password);
      else await register(form.name, form.email, form.password);
    } catch (err) {
      setError(errorMessage(err));
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrapper">
      <form className="card auth-card" onSubmit={onSubmit}>
        <h1>💶 Control de gastos</h1>
        <p className="muted">{mode === 'login' ? 'Inicia sesión para continuar' : 'Crea tu cuenta'}</p>

        {mode === 'register' && (
          <label>
            Nombre
            <input value={form.name} onChange={set('name')} required maxLength={100} autoComplete="name" />
          </label>
        )}
        <label>
          Email
          <input type="email" value={form.email} onChange={set('email')} required autoComplete="email" />
        </label>
        <label>
          Contraseña
          <input
            type="password"
            value={form.password}
            onChange={set('password')}
            required
            minLength={mode === 'register' ? 8 : undefined}
            autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
          />
        </label>

        {error && <p className="error" role="alert">{error}</p>}

        <button className="btn btn-primary" disabled={busy}>
          {mode === 'login' ? 'Entrar' : 'Registrarme'}
        </button>
        <button
          type="button"
          className="btn btn-link"
          onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(null); }}
        >
          {mode === 'login' ? '¿No tienes cuenta? Regístrate' : '¿Ya tienes cuenta? Inicia sesión'}
        </button>
      </form>
    </div>
  );
}
