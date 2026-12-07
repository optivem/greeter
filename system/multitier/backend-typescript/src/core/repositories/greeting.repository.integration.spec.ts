import {
  PostgreSqlContainer,
  type StartedPostgreSqlContainer,
} from '@testcontainers/postgresql';
import { DataSource } from 'typeorm';
import { Greeting } from '../entities/greeting.entity';
import { applyMigrations } from '../../../test/support/migrations';

describe('greeting repository [integration]', () => {
  let postgres: StartedPostgreSqlContainer;
  let dataSource: DataSource;

  beforeAll(async () => {
    postgres = await new PostgreSqlContainer('postgres:16-alpine')
      .withDatabase('app')
      .withUsername('app')
      .withPassword('app')
      .start();
    await applyMigrations(postgres);
    dataSource = new DataSource({
      type: 'postgres',
      host: postgres.getHost(),
      port: postgres.getPort(),
      database: postgres.getDatabase(),
      username: postgres.getUsername(),
      password: postgres.getPassword(),
      entities: [Greeting],
      synchronize: false,
    });
    await dataSource.initialize();
  }, 120_000);

  afterAll(async () => {
    if (dataSource?.isInitialized) {
      await dataSource.destroy();
    }
    if (postgres) {
      await postgres.stop();
    }
  }, 60_000);

  it('saves a greeting and reads it back', async () => {
    const repository = dataSource.getRepository(Greeting);
    const greetedAt = new Date('2026-01-01T00:00:00.000Z');

    const saved = await repository.save(
      repository.create({ userId: '1', userName: 'Leanne Graham', greetedAt }),
    );

    const found = await repository.findOneByOrFail({ id: saved.id });
    expect(found.userId).toBe('1');
    expect(found.userName).toBe('Leanne Graham');
    expect(found.greetedAt).toEqual(greetedAt);
  });
});
