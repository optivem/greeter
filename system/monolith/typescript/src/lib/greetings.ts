import { insertGreeting } from './db';
import { UserNotFoundError, ValidationError } from './errors';
import { getUserName } from './external';
import { parseUserId } from './validation';

/**
 * Greets the user by the name JSONPlaceholder has for the id, and records the greeting served.
 * Throws ValidationError for an invalid id, UserNotFoundError when JSONPlaceholder has no such user,
 * and JsonPlaceholderUnavailableError when it cannot answer.
 */
export async function greet(userId: string): Promise<{ message: string }> {
  const parsed = parseUserId(userId);
  if (!parsed.ok) {
    throw new ValidationError(parsed.errors);
  }
  const name = await getUserName(parsed.value);
  if (name === null) {
    throw new UserNotFoundError(parsed.value);
  }
  await insertGreeting({ userId: Number(parsed.value), userName: name, greetedAt: new Date() });
  return { message: `Hello, ${name}!` };
}
