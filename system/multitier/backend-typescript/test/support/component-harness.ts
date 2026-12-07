import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { ConfigService } from '@nestjs/config';
import * as http from 'http';
import type { AddressInfo } from 'net';
import {
  PostgreSqlContainer,
  type StartedPostgreSqlContainer,
} from '@testcontainers/postgresql';
import { DataSource, type Repository } from 'typeorm';
import { AppModule } from '../../src/app.module';
import { configureApp } from '../../src/configure-app';
import { Greeting } from '../../src/core/entities/greeting.entity';
import { applyMigrations } from './migrations';
import request from 'supertest';

/**
 * A tiny in-process HTTP stub server (the Node analogue of WireMock used by the Java harness).
 * Routes are registered per test and matched by `METHOD path`; everything else 404s.
 * Used instead of nock because the gateway calls out via global `fetch` (undici), which nock's
 * `http.ClientRequest` patching does not intercept: a real socket the app can fetch from does.
 */
class StubServer {
  private readonly server: http.Server;
  private readonly routes = new Map<
    string,
    { status: number; body?: unknown }
  >();
  url = '';

  constructor() {
    this.server = http.createServer((req, res) => {
      const route = this.routes.get(`${req.method ?? 'GET'} ${req.url ?? ''}`);
      const status = route?.status ?? 404;
      res.writeHead(status, { 'Content-Type': 'application/json' });
      res.end(route?.body === undefined ? '' : JSON.stringify(route.body));
    });
  }

  async start(): Promise<void> {
    await new Promise<void>((resolve) =>
      this.server.listen(0, '127.0.0.1', resolve),
    );
    const port = (this.server.address() as AddressInfo).port;
    this.url = `http://127.0.0.1:${port}`;
  }

  stub(method: string, path: string, status: number, body?: unknown): void {
    this.routes.set(`${method} ${path}`, { status, body });
  }

  reset(): void {
    this.routes.clear();
  }

  async stop(): Promise<void> {
    await new Promise<void>((resolve, reject) =>
      this.server.close((err) => (err ? reject(err) : resolve())),
    );
  }
}

/**
 * In-process component-test harness: boots the Nest app on a random port (real HTTP over a real
 * socket), backs it with a Testcontainers-managed Postgres and stubs JSONPlaceholder with an
 * in-process stub server on 127.0.0.1. No docker compose, no deployment. Mirrors the Java
 * `BaseComponentTest`.
 */
export class ComponentHarness {
  app!: INestApplication;
  port!: number;
  dataSource!: DataSource;
  greetingRepo!: Repository<Greeting>;
  private postgres!: StartedPostgreSqlContainer;
  private readonly jsonPlaceholder = new StubServer();

  async start(): Promise<void> {
    this.postgres = await new PostgreSqlContainer('postgres:16-alpine')
      .withDatabase('app')
      .withUsername('app')
      .withPassword('app')
      .start();

    await this.jsonPlaceholder.start();

    await applyMigrations(this.postgres);

    // The real AppModule; only configuration is replaced, pointing it at the container and the stub.
    const config: Record<string, string> = {
      POSTGRES_DB_HOST: this.postgres.getHost(),
      POSTGRES_DB_PORT: String(this.postgres.getPort()),
      POSTGRES_DB_NAME: this.postgres.getDatabase(),
      POSTGRES_DB_USER: this.postgres.getUsername(),
      POSTGRES_DB_PASSWORD: this.postgres.getPassword(),
      NODE_ENV: 'production', // turns off TypeORM query logging
      JSONPLACEHOLDER_API_URL: this.jsonPlaceholder.url,
    };
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(ConfigService)
      .useValue({
        get: (key: string, defaultValue?: unknown) =>
          config[key] ?? defaultValue,
      })
      .compile();

    this.app = moduleRef.createNestApplication();
    configureApp(this.app);
    await this.app.listen(0);

    const server = this.app.getHttpServer() as http.Server;
    this.port = (server.address() as AddressInfo).port;

    this.dataSource = moduleRef.get(DataSource);
    this.greetingRepo = this.dataSource.getRepository(Greeting);
  }

  async stop(): Promise<void> {
    await this.app.close();
    await this.jsonPlaceholder.stop();
    await this.postgres.stop();
  }

  /** Clears the JSONPlaceholder stub and empties the DB: call before each test. */
  async resetState(): Promise<void> {
    this.jsonPlaceholder.reset();
    await this.greetingRepo.clear();
  }

  baseUrl(): string {
    return `http://127.0.0.1:${this.port}`;
  }

  /** A client that calls the API; there is no sign-in, so every call is made by the public caller. */
  api() {
    return request.agent(this.httpServer());
  }

  httpServer(): http.Server {
    return this.app.getHttpServer() as http.Server;
  }

  // --- JSONPlaceholder stub helpers ---

  returnsUser(userId: string, name: string): void {
    this.jsonPlaceholder.stub('GET', `/users/${userId}`, 200, {
      id: Number(userId),
      name,
    });
  }

  returnsNoUser(userId: string): void {
    this.jsonPlaceholder.stub('GET', `/users/${userId}`, 404, {});
  }

  /** JSONPlaceholder answers every call to this user with a server error. */
  failsForUser(userId: string): void {
    this.jsonPlaceholder.stub('GET', `/users/${userId}`, 500, {});
  }
}
