import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom';
import VerificationPage from './pages/VerificationPage';
import CategoryRequestsPage from './pages/CategoryRequestsPage';
import CategoriesPage from './pages/CategoriesPage';
import ReportsPage from './pages/ReportsPage';
import SubscriptionsPage from './pages/SubscriptionsPage';

const nav = [
  ['/', 'Verification'],
  ['/category-requests', 'Category requests'],
  ['/categories', 'Categories'],
  ['/reports', 'Reports'],
  ['/subscriptions', 'Subscriptions'],
] as const;

function App() {
  return (
    <div style={{ display: 'flex', fontFamily: 'system-ui, sans-serif', minHeight: '100vh' }}>
      <aside style={{ width: 220, padding: 16, borderRight: '1px solid #ddd' }}>
        <h2>KaamKaaj Admin</h2>
        {nav.map(([to, label]) => (
          <div key={to} style={{ margin: '8px 0' }}>
            <NavLink to={to} end>
              {label}
            </NavLink>
          </div>
        ))}
      </aside>
      <main style={{ flex: 1, padding: 24 }}>
        <Routes>
          <Route path="/" element={<VerificationPage />} />
          <Route path="/category-requests" element={<CategoryRequestsPage />} />
          <Route path="/categories" element={<CategoriesPage />} />
          <Route path="/reports" element={<ReportsPage />} />
          <Route path="/subscriptions" element={<SubscriptionsPage />} />
        </Routes>
      </main>
    </div>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
