// Shared helpers for unit, component and Pact consumer tests.
import type { ReactElement } from 'react';
import { render, type RenderOptions } from '@testing-library/react';
import { vi } from 'vitest';
import { NotificationProvider } from '../contexts/NotificationContext';

/** Render a page/component inside the app-level provider it expects: the NotificationProvider. */
export function renderWithProviders(ui: ReactElement, opts: Omit<RenderOptions, 'wrapper'> = {}) {
  return render(<NotificationProvider>{ui}</NotificationProvider>, opts);
}

/**
 * Route the production services' relative `/api/*` calls to an absolute base
 * URL (e.g. a Pact mock server). Production code calls `fetch('/api/greetings/1')`
 * with a relative URL; under jsdom that has no origin, so we rewrite it.
 * Pair it with vi.unstubAllGlobals() in afterEach.
 */
export function routeApiTo(baseUrl: string): void {
  const realFetch = globalThis.fetch.bind(globalThis);
  vi.stubGlobal('fetch', (input: RequestInfo | URL, init?: RequestInit) => {
    const urlFromInput = input instanceof URL ? input.href : (input as Request).url;
    let url = typeof input === 'string' ? input : urlFromInput;
    if (url.startsWith('/')) {
      url = baseUrl.replace(/\/$/, '') + url;
    }
    return realFetch(url, init);
  });
}
