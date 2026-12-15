/**
 * Diseño común de las páginas autenticadas.
 *
 * @packageDocumentation
 */

import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

/** Barra superior con navegación y botón de salida, más el contenido de la ruta activa (`Outlet`). */
export default function Layout() {
  const { user, logout } = useAuth();

  return (
    <>
      <header className="topbar">
        <strong className="brand">💶 Control de gastos</strong>
        <nav>
          <NavLink to="/" end>Resumen</NavLink>
          <NavLink to="/gastos">Gastos</NavLink>
          <NavLink to="/categorias">Categorías</NavLink>
        </nav>
        <div className="user">
          <span>{user?.name}</span>
          <button className="btn btn-ghost" onClick={logout}>Salir</button>
        </div>
      </header>
      <main className="container">
        <Outlet />
      </main>
    </>
  );
}
