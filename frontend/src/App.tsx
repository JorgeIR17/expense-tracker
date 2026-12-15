/**
 * Definición de las rutas de la aplicación.
 *
 * @packageDocumentation
 */

import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext';
import Layout from './components/Layout';
import CategoriesPage from './pages/CategoriesPage';
import DashboardPage from './pages/DashboardPage';
import ExpensesPage from './pages/ExpensesPage';
import LoginPage from './pages/LoginPage';

/**
 * Componente raíz.
 *
 * Sin sesión muestra solo la pantalla de acceso; con sesión muestra el diseño principal
 * y las páginas Resumen (`/`), Gastos (`/gastos`) y Categorías (`/categorias`).
 */
export default function App() {
  const { user } = useAuth();

  if (!user) {
    return (
      <Routes>
        <Route path="*" element={<LoginPage />} />
      </Routes>
    );
  }

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<DashboardPage />} />
        <Route path="gastos" element={<ExpensesPage />} />
        <Route path="categorias" element={<CategoriesPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
