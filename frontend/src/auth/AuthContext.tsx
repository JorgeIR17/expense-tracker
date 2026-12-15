/**
 * Contexto de autenticación: guarda la sesión del usuario y ofrece login, registro y logout
 * a toda la aplicación mediante {@link useAuth}.
 *
 * @packageDocumentation
 */

import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api, AUTH_EXPIRED_EVENT, tokenStore } from '../api/client';
import type { AuthResponse } from '../api/types';

/** Datos del usuario con sesión iniciada. */
export interface User {
  name: string;
  email: string;
}

/** Valor expuesto por el contexto de autenticación. */
export interface AuthContextValue {
  /** Usuario actual, o `null` si no hay sesión. */
  user: User | null;
  /**
   * Inicia sesión y guarda el token.
   *
   * @throws `ApiError` si las credenciales son incorrectas
   */
  login: (email: string, password: string) => Promise<void>;
  /**
   * Crea una cuenta e inicia sesión con ella.
   *
   * @throws `ApiError` si el email ya existe o los datos no son válidos
   */
  register: (name: string, email: string, password: string) => Promise<void>;
  /** Cierra la sesión y borra el token. */
  logout: () => void;
}

/** Clave de `localStorage` donde se guardan los datos del usuario. */
const USER_KEY = 'expense-tracker.user';
/** Contexto de React que contiene el estado de autenticación. */
const AuthContext = createContext<AuthContextValue | null>(null);

/**
 * Recupera la sesión guardada al arrancar la aplicación.
 *
 * @returns el usuario guardado, o `null` si no hay sesión válida
 */
function loadUser(): User | null {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw && tokenStore.get() ? (JSON.parse(raw) as User) : null;
  } catch {
    return null;
  }
}

/**
 * Proveedor del contexto de autenticación. Debe envolver a toda la aplicación.
 *
 * @param props - componentes hijos que tendrán acceso a la sesión
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(loadUser);

  /**
   * Guarda el token y el usuario tras un login o registro correctos.
   *
   * @param res - respuesta de autenticación de la API
   */
  const startSession = useCallback((res: AuthResponse) => {
    const next = { name: res.name, email: res.email };
    tokenStore.set(res.token);
    localStorage.setItem(USER_KEY, JSON.stringify(next));
    setUser(next);
  }, []);

  /** Elimina el token y el usuario guardados y limpia el estado. */
  const logout = useCallback(() => {
    tokenStore.clear();
    localStorage.removeItem(USER_KEY);
    setUser(null);
  }, []);

  // El cliente HTTP avisa cuando el servidor responde 401 (token caducado)
  useEffect(() => {
    window.addEventListener(AUTH_EXPIRED_EVENT, logout);
    return () => window.removeEventListener(AUTH_EXPIRED_EVENT, logout);
  }, [logout]);

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      login: async (email, password) => startSession(await api.login({ email, password })),
      register: async (name, email, password) => startSession(await api.register({ name, email, password })),
      logout,
    }),
    [user, startSession, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

/**
 * Hook para acceder a la sesión desde cualquier componente.
 *
 * @returns el usuario actual y las funciones `login`, `register` y `logout`
 * @throws Error si se usa fuera de {@link AuthProvider}
 */
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return ctx;
}
