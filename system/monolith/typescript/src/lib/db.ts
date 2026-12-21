import { Pool } from 'pg';
import { envOrDefault } from './env';

const pool = new Pool({
  host: envOrDefault('POSTGRES_DB_HOST', 'localhost'),
  port: Number.parseInt(envOrDefault('POSTGRES_DB_PORT', '5432'), 10),
  database: envOrDefault('POSTGRES_DB_NAME', 'app'),
  user: envOrDefault('POSTGRES_DB_USER', 'app'),
  password: envOrDefault('POSTGRES_DB_PASSWORD', 'app'),
});

/** True when a trivial query succeeds; the readiness probe's only check. */
export async function isDatabaseReachable(): Promise<boolean> {
  try {
    await pool.query('SELECT 1');
    return true;
  } catch {
    return false;
  }
}

// optivem-sample:begin
/** greetings: one row per greeting served. */
export interface GreetingRow {
  // pg returns BIGINT as a string, so no precision is lost to a JS number.
  id: string;
  user_id: string;
  user_name: string;
  greeted_at: Date;
}

/** Records a greeting served: who was greeted (JSONPlaceholder user id and name) and when. */
export async function insertGreeting(greeting: { userId: number; userName: string; greetedAt: Date }): Promise<GreetingRow> {
  const result = await pool.query<GreetingRow>(
    `INSERT INTO greetings (user_id, user_name, greeted_at)
     VALUES ($1, $2, $3)
     RETURNING id, user_id, user_name, greeted_at`,
    [greeting.userId, greeting.userName, greeting.greetedAt]
  );
  const row = result.rows[0];
  if (!row) {
    throw new Error('Inserting a greeting returned no row');
  }
  return row;
}

export async function findGreetingById(id: string): Promise<GreetingRow | null> {
  const result = await pool.query<GreetingRow>(
    'SELECT id, user_id, user_name, greeted_at FROM greetings WHERE id = $1',
    [id]
  );
  return result.rows[0] ?? null;
}
// optivem-sample:end

// Releases the connection pool. Tests must call this before stopping a
// Testcontainers Postgres, otherwise the container shutdown surfaces as an
// unhandled "terminating connection due to administrator command" pool error.
export async function closePool(): Promise<void> {
  await pool.end();
}
