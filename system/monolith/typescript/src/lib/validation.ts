import type { FieldError } from './errors';

export type ValidationResult<T> = { ok: true; value: T } | { ok: false; errors: FieldError[] };

// A JSONPlaceholder user id: digits only, at most 9 of them (so it fits an int and a BIGINT).
const USER_ID_PATTERN = /^[0-9]{1,9}$/;

export const USER_ID_INVALID = 'User id must be a positive integer';

export function parseUserId(userId: string): ValidationResult<string> {
  if (!USER_ID_PATTERN.test(userId)) {
    return { ok: false, errors: [{ field: 'userId', message: USER_ID_INVALID }] };
  }
  return { ok: true, value: userId };
}
