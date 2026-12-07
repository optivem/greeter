// Settings resolved at runtime from /config.js (container env vars).

interface RuntimeConfig {
  /** OTLP/HTTP base URL the browser exports traces to (src/telemetry); empty or absent leaves tracing off. */
  otelExporterOtlpEndpoint?: string;
}

declare global {
  interface Window {
    __APP_CONFIG__?: RuntimeConfig;
  }
}

export {};
