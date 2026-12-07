import { z } from 'zod';
import { envOrDefault } from './env';
import { HttpStatusError, callIdempotent } from './resilience';

const JSONPLACEHOLDER_API_URL = () => envOrDefault('JSONPLACEHOLDER_API_URL', 'https://jsonplaceholder.typicode.com');

// Only the field the greeting uses is required; anything else in the response (address, company, ...) is ignored.
const userSchema = z.object({ name: z.string() });

/**
 * JSONPlaceholder could not answer: it is unreachable, timed out, returned an error status or a malformed
 * response. A user it reports as missing (404) is not this; that is an unknown user.
 */
export class JsonPlaceholderUnavailableError extends Error {
  constructor(message: string, options?: ErrorOptions) {
    super(message, options);
    this.name = 'JsonPlaceholderUnavailableError';
  }
}

/** The name JSONPlaceholder has for this user id, or null when it has no such user. */
export async function getUserName(userId: string): Promise<string | null> {
  try {
    return await callIdempotent('jsonplaceholder', async (signal) => {
      const response = await fetch(`${JSONPLACEHOLDER_API_URL()}/users/${encodeURIComponent(userId)}`, {
        cache: 'no-store',
        signal,
      });
      if (response.status === 404) {
        return null;
      }
      if (!response.ok) {
        throw new HttpStatusError(`Failed to fetch user ${userId}: ${response.status}`, response.status);
      }
      return (await parseResponse(response, userSchema, `user ${userId}`)).name;
    });
  } catch (error) {
    // Any failure to get an answer (network error, timeout, error status, malformed body, open breaker).
    const reason = error instanceof Error ? error.message : String(error);
    throw new JsonPlaceholderUnavailableError(`JSONPlaceholder unavailable: ${reason}`, { cause: error });
  }
}

// A malformed response fails here, naming what was fetched, instead of as a TypeError further down.
async function parseResponse<T>(response: Response, schema: z.ZodType<T>, what: string): Promise<T> {
  const body: unknown = await response.json();
  const result = schema.safeParse(body);
  if (!result.success) {
    throw new Error(`Malformed ${what} response: ${z.prettifyError(result.error)}`, { cause: result.error });
  }
  return result.data;
}
