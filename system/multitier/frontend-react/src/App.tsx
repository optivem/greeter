import { BrowserRouter, Routes, Route, useLocation } from 'react-router-dom';
import { useEffect } from 'react';
import { ErrorBoundary } from './components';
import { NotificationProvider } from './contexts/NotificationContext';
import { useNotificationContext } from './contexts/useNotificationContext';
import { CartProvider } from './contexts/CartContext';
import { CatalogProvider } from './contexts/CatalogContext';
import {
  Account,
  AdminCoupons,
  Cart,
  Catalog,
  Checkout,
  OrderConfirmation,
  OrderDetails,
  OrderHistory,
  ProductDetail,
  QuickOrder,
} from './pages';

/**
 * Component that clears notifications on route change
 */
function RouteChangeHandler() {
  const location = useLocation();
  const { clearNotification } = useNotificationContext();

  useEffect(() => {
    clearNotification();
  }, [location.pathname, clearNotification]);

  return null;
}

/**
 * Main application component with routing configuration (storefront-ux §2).
 * Every page is public: there is no sign-in.
 * Wrapped in ErrorBoundary for graceful error handling; the providers hold the notification, catalog and cart state.
 */
export function App() {
  return (
    <ErrorBoundary>
      <NotificationProvider>
        <CatalogProvider>
          <CartProvider>
            <BrowserRouter>
              <RouteChangeHandler />
              <Routes>
                <Route path="/" element={<Catalog />} />
                <Route path="/products/:sku" element={<ProductDetail />} />
                <Route path="/cart" element={<Cart />} />
                <Route path="/checkout" element={<Checkout />} />
                <Route path="/checkout/confirmation" element={<OrderConfirmation />} />
                <Route path="/new-order" element={<QuickOrder />} />
                <Route path="/order-history" element={<OrderHistory />} />
                <Route path="/order-details/:orderNumber" element={<OrderDetails />} />
                <Route path="/account" element={<Account />} />
                <Route path="/admin-coupons" element={<AdminCoupons />} />
              </Routes>
            </BrowserRouter>
          </CartProvider>
        </CatalogProvider>
      </NotificationProvider>
    </ErrorBoundary>
  );
}
