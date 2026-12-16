import type { INestApplication } from '@nestjs/common';
import { GlobalExceptionFilter } from './api/exception/global-exception.filter';

// Request/response pipeline shared by main.ts and the component harness, so tests run the same app.
export function configureApp(app: INestApplication): void {
  app.useGlobalFilters(new GlobalExceptionFilter());
}
