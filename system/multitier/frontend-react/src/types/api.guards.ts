// Runtime guards for API responses: a response is checked against its declared type
// instead of being cast, so a malformed body fails as an error result, not a TypeError while rendering.

// optivem-sample:begin
import type { GreetingResponse } from './api.types';
// optivem-sample:end
import type { ProblemDetail, ValidationError } from './error.types';

export type Guard<T> = (value: unknown) => value is T;

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

const isString = (value: unknown): value is string => typeof value === 'string';

// optivem-sample:begin
export const isGreetingResponse = (value: unknown): value is GreetingResponse =>
  isObject(value) && isString(value.message);
// optivem-sample:end

const isValidationError = (value: unknown): value is ValidationError =>
  isObject(value) && isString(value.field) && isString(value.message);

export const isProblemDetail = (value: unknown): value is ProblemDetail =>
  isObject(value) &&
  typeof value.status === 'number' &&
  (value.detail == null || isString(value.detail)) &&
  (value.errors == null || (Array.isArray(value.errors) && value.errors.every(isValidationError)));
