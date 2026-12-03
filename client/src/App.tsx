import { BrowserRouter, Route, Routes } from 'react-router';
import AppLayout from './components/layout/AppLayout';
import AuthProvider from './features/auth/AuthProvider';
import RequireAuth from './features/auth/components/RequireAuth';
import RequireAdmin from './features/auth/components/RequireAdmin';
import LoginPage from './features/auth/pages/LoginPage';
import DashboardPage from './features/dashboard/pages/DashboardPage';
import WarehousesPage from './features/warehouses/pages/WarehousesPage';
import StorePage from './features/inventory/pages/StorePage.tsx';
import ShipmentsPage from './features/shipments/pages/ShipmentsPage';
import AddWarehousePage from './features/warehouses/pages/AddWarehousePage';
import EditWarehousePage from './features/warehouses/pages/EditWarehousePage';
import WarehouseDetailPage from './features/warehouses/pages/WarehouseDetailPage';
import OptimizationReviewPage from './features/optimization/pages/OptimizationReviewPage';
import ProductsPage from './features/products/pages/ProductsPage';
import AddProductPage from './features/products/pages/AddProductPage';
import EditProductPage from './features/products/pages/EditProductPage';
import AccountsPage from './features/accounts/pages/AccountsPage';
import AddAccountPage from './features/accounts/pages/AddAccountPage';
import EditAccountPage from './features/accounts/pages/EditAccountPage';
import AccountAccessPage from './features/accounts/pages/AccountAccessPage';
import AccountWarehousesPage from './features/accounts/pages/AccountWarehousesPage';

export default function App() {
  return (
      <BrowserRouter>
        <AuthProvider>
          <Routes>
            <Route path="login" element={<LoginPage />} />

            <Route
                element={
                  <RequireAuth>
                    <AppLayout />
                  </RequireAuth>
                }
            >
              <Route index element={<DashboardPage />} />

              <Route element={<RequireAdmin />}>
                <Route path="accounts" element={<AccountsPage />} />
                <Route path="accounts/new" element={<AddAccountPage />} />
                <Route path="accounts/:id/edit" element={<EditAccountPage />} />
                <Route path="accounts/:id/access" element={<AccountAccessPage />} />
                <Route path="accounts/:id/warehouses" element={<AccountWarehousesPage />} />
              </Route>

              <Route path="warehouses" element={<WarehousesPage />} />
              <Route path="warehouses/new" element={<AddWarehousePage />} />
              <Route path="warehouses/:id" element={<WarehouseDetailPage />} />
              <Route path="warehouses/:id/edit" element={<EditWarehousePage />} />
              <Route path="products" element={<ProductsPage />} />
              <Route path="products/new" element={<AddProductPage />} />
              <Route path="products/:id/edit" element={<EditProductPage />} />
              <Route path="inventory" element={<StorePage />} />
              <Route path="shipments" element={<ShipmentsPage />} />
              <Route path="optimization" element={<OptimizationReviewPage />} />
              <Route path="*" element={<h1>Page not found</h1>} />
            </Route>
          </Routes>
        </AuthProvider>
      </BrowserRouter>
  );
}