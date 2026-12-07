import { ComponentHarness } from '../support/component-harness';

describe('greeting [component]', () => {
  const harness = new ComponentHarness();

  beforeAll(async () => {
    await harness.start();
  }, 120_000);

  afterAll(async () => {
    await harness.stop();
  }, 60_000);

  beforeEach(async () => {
    await harness.resetState();
  });

  it('serves the health endpoint', async () => {
    const response = await harness.api().get('/health');
    expect(response.status).toBe(200);
    expect(response.body).toEqual({ status: 'UP' });
  });

  it('reports the backend as up', async () => {
    const response = await harness.api().get('/api/status/backend');
    expect(response.status).toBe(200);
    expect(response.body).toEqual({ status: 'UP' });
  });

  it('greets the user by name and records the greeting', async () => {
    harness.returnsUser('1', 'Leanne Graham');

    const response = await harness.api().get('/api/greetings/1');

    expect(response.status).toBe(200);
    expect(response.body).toEqual({ message: 'Hello, Leanne Graham!' });
    const saved = await harness.greetingRepo.find();
    expect(saved).toHaveLength(1);
    expect(saved[0]?.userId).toBe('1');
    expect(saved[0]?.userName).toBe('Leanne Graham');
  });

  it('answers not found for an unknown user', async () => {
    harness.returnsNoUser('9999');

    const response = await harness.api().get('/api/greetings/9999');

    expect(response.status).toBe(404);
    expect((response.body as { detail: string }).detail).toBe(
      'User with id 9999 does not exist',
    );
    expect(await harness.greetingRepo.count()).toBe(0);
  });

  it('rejects a user id that is not a number', async () => {
    const response = await harness.api().get('/api/greetings/abc');

    expect(response.status).toBe(422);
    const body = response.body as {
      detail: string;
      errors: { field: string; message: string }[];
    };
    expect(body.detail).toBe(
      'The request contains one or more validation errors',
    );
    expect(body.errors).toEqual([
      { field: 'userId', message: 'User id must be a positive integer' },
    ]);
  });

  it('answers service unavailable when JSONPlaceholder fails', async () => {
    harness.failsForUser('1');

    const response = await harness.api().get('/api/greetings/1');

    expect(response.status).toBe(503);
    expect(response.headers['retry-after']).toBe('10');
    expect(await harness.greetingRepo.count()).toBe(0);
  }, 30_000);

  it('serves the OpenAPI document', async () => {
    const response = await harness.api().get('/v3/api-docs');

    expect(response.status).toBe(200);
    const body = response.body as {
      info: { title: string };
      paths: Record<string, unknown>;
    };
    expect(body.info.title).toBe('MyGreeter API');
    expect(body.paths).toHaveProperty('/api/greetings/{userId}');
  });
});
