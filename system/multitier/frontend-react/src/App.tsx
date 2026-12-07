import { ErrorBoundary } from './components/ErrorBoundary';
import { NotificationProvider } from './contexts/NotificationContext';
import { Greeting } from './pages/Greeting';

/**
 * Main application component: the single greeting page, public (there is no sign-in).
 * Wrapped in ErrorBoundary for graceful error handling; the provider holds the notification state.
 */
export function App() {
  return (
    <ErrorBoundary>
      <NotificationProvider>
        <Greeting />
      </NotificationProvider>
    </ErrorBoundary>
  );
}
