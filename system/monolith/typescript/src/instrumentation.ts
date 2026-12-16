// Next.js instrumentation hook (runs once per server start, before any request is handled).
export async function register(): Promise<void> {
  if (process.env.NEXT_RUNTIME === 'nodejs') {
    // With APP_PROFILE=prod (production deploy only), refuse to start on test-default secrets.
    const { ensureSafeForProduction } = await import('./lib/production-config-guard');
    ensureSafeForProduction();
  }
}
