import { trace } from '@opentelemetry/api';
import { NextResponse } from 'next/server';
import { logger } from './logger';
import { breakerOpenSeconds } from './resilience';

const BASE_URL = 'https://api.my-company.example/errors';

// RFC 7807 problem details go out as application/problem+json, matching the Java and .NET
// backends. NextResponse.json only defaults Content-Type to application/json when none is set.
const PROBLEM_JSON_CONTENT_TYPE = 'application/problem+json';

/**
 * Every problem body carries the active span's trace id as `traceId`, so an error a user reports can be found in the
 * logs (logged there as trace_id). Absent outside a span or with tracing off, exactly like the log field.
 */
export function withTraceId(body: Record<string, unknown>): Record<string, unknown> {
  const spanContext = trace.getActiveSpan()?.spanContext();
  return spanContext ? { ...body, traceId: spanContext.traceId } : body;
}

function problemResponse(body: Record<string, unknown>, init: { status: number; headers?: Record<string, string> }) {
  return NextResponse.json(withTraceId(body), {
    ...init,
    headers: { ...init.headers, 'Content-Type': PROBLEM_JSON_CONTENT_TYPE },
  });
}

export interface FieldError {
  field: string;
  message: string;
  code?: string;
  rejectedValue?: unknown;
}

export function validationErrorResponse(errors: FieldError[]) {
  return problemResponse(
    {
      type: `${BASE_URL}/validation-error`,
      title: 'Validation Error',
      status: 422,
      detail: 'The request contains one or more validation errors',
      timestamp: new Date().toISOString(),
      errors,
    },
    { status: 422 }
  );
}

export function notFoundResponse(detail: string) {
  return problemResponse(
    {
      type: `${BASE_URL}/resource-not-found`,
      title: 'Resource Not Found',
      status: 404,
      detail,
      timestamp: new Date().toISOString(),
    },
    { status: 404 }
  );
}

// The JSONPlaceholder failure details (URL, status, body) are logged server-side only; the client is told user
// information is temporarily unavailable, and for how long to wait (the breaker's open time).
const JSONPLACEHOLDER_UNAVAILABLE_DETAIL = "User information can't be retrieved right now";

export function jsonPlaceholderUnavailableResponse(error: unknown) {
  logger.error('JSONPlaceholder unavailable', error);
  return problemResponse(
    {
      type: `${BASE_URL}/service-unavailable`,
      title: 'Service Unavailable',
      status: 503,
      detail: JSONPLACEHOLDER_UNAVAILABLE_DETAIL,
      timestamp: new Date().toISOString(),
    },
    { status: 503, headers: { 'Retry-After': String(breakerOpenSeconds()) } }
  );
}

// The exception is logged server-side only. Its message can carry internals (SQL, connection
// strings, stack fragments), so the client gets a generic detail instead.
const GENERAL_ERROR_DETAIL = 'An unexpected error occurred. Please try again later.';

export function internalErrorResponse(error: unknown) {
  logger.error('Unexpected error occurred', error);
  return problemResponse(
    {
      type: `${BASE_URL}/internal-server-error`,
      title: 'Internal Server Error',
      status: 500,
      detail: GENERAL_ERROR_DETAIL,
      timestamp: new Date().toISOString(),
    },
    { status: 500 }
  );
}
