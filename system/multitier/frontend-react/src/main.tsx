import React from 'react';
import ReactDOM from 'react-dom/client';
// Imported, not linked from public/: the bundle gives it a content-hashed name, so a deploy never
// leaves a returning browser on a cached old copy.
import './styles/greeter.css';
import 'bootstrap/dist/css/bootstrap.min.css';
import './i18n';
import { App } from './App';

const rootElement = document.getElementById('root');
if (!rootElement) {
  throw new Error('Root element not found');
}

ReactDOM.createRoot(rootElement).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
