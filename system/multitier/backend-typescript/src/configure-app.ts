import type { INestApplication } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import {
  DEFAULT_BREAKER_HALF_OPEN_AFTER_MS,
  GlobalExceptionFilter,
  retryAfterSecondsFrom,
} from './api/exception/global-exception.filter';
import { setUpOpenApi } from './api/openapi/openapi-document';
import { useSecurityHeaders } from './api/security/security-headers';
import { isProdProfile } from './config/production-config.guard';

// Request/response pipeline shared by main.ts and the component harness, so tests run the same app.
export function configureApp(app: INestApplication): void {
  useSecurityHeaders(app);
  // Retry-After on a 503 is the JSONPlaceholder breaker's half-open delay, the same setting the breaker uses.
  const halfOpenAfterMs = Number(
    app
      .get(ConfigService)
      .get<string>(
        'EXTERNAL_BREAKER_HALF_OPEN_AFTER_MS',
        String(DEFAULT_BREAKER_HALF_OPEN_AFTER_MS),
      ),
  );
  app.useGlobalFilters(
    new GlobalExceptionFilter(retryAfterSecondsFrom(halfOpenAfterMs)),
  );
  // No OpenAPI document or Swagger UI in production (B-PRG 4.4); local and pipeline stacks keep them.
  if (!isProdProfile()) {
    setUpOpenApi(app);
  }
}
