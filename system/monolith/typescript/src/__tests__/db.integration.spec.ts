import { Client } from 'pg';
import {
  PostgreSqlContainer,
  type StartedPostgreSqlContainer,
} from '@testcontainers/postgresql';
import * as fs from 'fs';
import * as path from 'path';
import type * as DbModule from '../lib/db';

// Canonical schema — the same migrations Flyway applies for the Java backend
// (system/db/migrations). Applied to the throwaway container so the test
// exercises the real DDL.
const MIGRATIONS_DIR = path.resolve(__dirname, '../../../../db/migrations');

async function applyMigrations(
  container: StartedPostgreSqlContainer,
): Promise<void> {
  const client = new Client({
    host: container.getHost(),
    port: container.getPort(),
    user: container.getUsername(),
    password: container.getPassword(),
    database: container.getDatabase(),
  });
  await client.connect();
  try {
    const files = fs
      .readdirSync(MIGRATIONS_DIR)
      .filter((f) => f.endsWith('.sql'))
      .sort();
    for (const file of files) {
      const sql = fs.readFileSync(path.join(MIGRATIONS_DIR, file), 'utf8');
      await client.query(sql);
    }
  } finally {
    await client.end();
  }
}

describe('db adapter [integration]', () => {
  let postgres: StartedPostgreSqlContainer;
  let db: typeof DbModule;

  beforeAll(async () => {
    postgres = await new PostgreSqlContainer('postgres:16-alpine')
      .withDatabase('app')
      .withUsername('app')
      .withPassword('app')
      .start();

    await applyMigrations(postgres);

    // Set env BEFORE importing db.ts: its pg Pool is built at module-load time
    // from these vars, so the dynamic import must come after they are set.
    process.env.POSTGRES_DB_HOST = postgres.getHost();
    process.env.POSTGRES_DB_PORT = String(postgres.getPort());
    process.env.POSTGRES_DB_NAME = postgres.getDatabase();
    process.env.POSTGRES_DB_USER = postgres.getUsername();
    process.env.POSTGRES_DB_PASSWORD = postgres.getPassword();

    db = await import('../lib/db');
  }, 120_000);

  afterAll(async () => {
    // Close the pg pool before stopping the container, else the shutdown
    // surfaces as an unhandled "terminating connection due to administrator
    // command" error and fails the suite.
    if (db) {
      await db.closePool();
    }
    if (postgres) {
      await postgres.stop();
    }
  }, 60_000);

  it('saves a greeting and reads it back', async () => {
    const greetedAt = new Date('2026-01-01T00:00:00.000Z');

    const saved = await db.insertGreeting({ userId: 1, userName: 'Leanne Graham', greetedAt });

    const found = await db.findGreetingById(saved.id);
    expect(found).not.toBeNull();
    expect(found?.user_id).toBe('1');
    expect(found?.user_name).toBe('Leanne Graham');
    expect(found?.greeted_at).toEqual(greetedAt);
  });

  it('reports the database as reachable', async () => {
    await expect(db.isDatabaseReachable()).resolves.toBe(true);
  });
});
