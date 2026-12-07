import type { INestApplication } from '@nestjs/common';
import { GlobalExceptionFilter } from './api/exception/global-exception.filter';
import { setUpOpenApi } from './api/openapi/openapi-document';
import { useSecurityHeaders } from './api/security/security-headers';
import { isProdProfile } from './config/production-config.guard';

// Request/response pipeline shared by main.ts and the component harness, so tests run the same app.
export function configureApp(app: INestApplication): void {
  useSecurityHeaders(app);
  app.useGlobalFilters(new GlobalExceptionFilter());
  // No OpenAPI document or Swagger UI in production (B-PRG 4.4); local and pipeline stacks keep them.
  if (!isProdProfile()) {
    setUpOpenApi(app);
  }
}
