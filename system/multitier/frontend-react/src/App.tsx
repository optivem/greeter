import { ErrorBoundary } from './components/ErrorBoundary';
import { NotificationProvider } from './contexts/NotificationContext';
// optivem-sample:begin
import { Greeting } from './pages/Greeting';
// optivem-sample:end

/**
 * Main application component: the single greeting page, public (there is no sign-in).
 * Wrapped in ErrorBoundary for graceful error handling; the provider holds the notification state.
 */
export function App() {
  return (
    <ErrorBoundary>
      <NotificationProvider>
        <main>
          {/* optivem-sample:begin */}
          <Greeting />
          {/* optivem-sample:end */}
        </main>
      </NotificationProvider>
    </ErrorBoundary>
  );
}
