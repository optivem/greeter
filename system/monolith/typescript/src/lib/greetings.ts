import { insertGreeting } from './db';
import { getUserName } from './external';

/** The user JSONPlaceholder has no record of. */
export const userNotFoundDetail = (userId: string) => `User with id ${userId} does not exist`;

/**
 * Greets the user by the name JSONPlaceholder has for the id, and records the greeting served.
 * Null when JSONPlaceholder has no such user. Throws JsonPlaceholderUnavailableError when it cannot answer.
 */
export async function greet(userId: string): Promise<{ message: string } | null> {
  const name = await getUserName(userId);
  if (name === null) {
    return null;
  }
  await insertGreeting({ userId: Number(userId), userName: name, greetedAt: new Date() });
  return { message: `Hello, ${name}!` };
}
