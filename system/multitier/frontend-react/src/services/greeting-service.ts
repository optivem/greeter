// Service layer for the greeting API.

import { fetchJson } from '../common';
import { isGreetingResponse } from '../types/api.guards';
import type { GreetingResponse } from '../types/api.types';
import type { Result } from '../types/result.types';

/** Asks the backend to greet a user. The id goes to the backend as typed: it does the validating. */
export function greet(userId: string): Promise<Result<GreetingResponse>> {
  return fetchJson(`/api/greetings/${encodeURIComponent(userId)}`, isGreetingResponse);
}
