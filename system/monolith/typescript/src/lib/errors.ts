import { NextResponse } from 'next/server';
import { JsonPlaceholderUnavailableError } from './external';
import { logger } from './logger';

// Errors go out as {title, status, detail[, errors]} with application/problem+json.
function problemResponse(body: Record<string, unknown>, status: number) {
  return NextResponse.json(body, { status, headers: { 'Content-Type': 'application/problem+json' } });
}

export interface FieldError {
  field: string;
  message: string;
  code?: string;
  rejectedValue?: unknown;
}

/** The request failed validation; mapped to 422. */
export class ValidationError extends Error {
  constructor(readonly errors: FieldError[]) {
    super('The request contains one or more validation errors');
    this.name = 'ValidationError';
  }
}

/** JSONPlaceholder has no record of the user; mapped to 404. */
export class UserNotFoundError extends Error {
  constructor(userId: string) {
    super(`User with id ${userId} does not exist`);
    this.name = 'UserNotFoundError';
  }
}

/** The one place that maps an error thrown by the greeting flow to its response. */
export function errorResponse(error: unknown) {
  if (error instanceof ValidationError) {
    return validationErrorResponse(error.errors);
  }
  if (error instanceof UserNotFoundError) {
    return notFoundResponse(error.message);
  }
  if (error instanceof JsonPlaceholderUnavailableError) {
    return jsonPlaceholderUnavailableResponse(error);
  }
  return internalErrorResponse(error);
}

function validationErrorResponse(errors: FieldError[]) {
  return problemResponse(
    {
      title: 'Validation Error',
      status: 422,
      detail: 'The request contains one or more validation errors',
      errors,
    },
    422
  );
}

function notFoundResponse(detail: string) {
  return problemResponse({ title: 'Resource Not Found', status: 404, detail }, 404);
}

// The JSONPlaceholder failure details are logged server-side only.
function jsonPlaceholderUnavailableResponse(error: unknown) {
  logger.error('JSONPlaceholder unavailable', error);
  return problemResponse(
    { title: 'Service Unavailable', status: 503, detail: "User information can't be retrieved right now" },
    503
  );
}

// The exception is logged server-side only; its message can carry internals.
function internalErrorResponse(error: unknown) {
  logger.error('Unexpected error occurred', error);
  return problemResponse(
    { title: 'Internal Server Error', status: 500, detail: 'An unexpected error occurred. Please try again later.' },
    500
  );
}
