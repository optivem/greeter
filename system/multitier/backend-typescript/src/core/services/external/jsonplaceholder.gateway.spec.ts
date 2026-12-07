import type { ConfigService } from '@nestjs/config';
import { JsonPlaceholderUnavailableException } from '../../exceptions/jsonplaceholder-unavailable.exception';
import { JsonPlaceholderGateway } from './jsonplaceholder.gateway';

function mockFetch(status: number, body: unknown) {
  return jest
    .spyOn(global, 'fetch')
    .mockImplementation(() =>
      Promise.resolve(new Response(JSON.stringify(body), { status })),
    );
}

describe('JsonPlaceholderGateway', () => {
  const config = {
    get: (key: string, fallback?: unknown) =>
      key === 'JSONPLACEHOLDER_API_URL'
        ? 'http://jsonplaceholder.test'
        : fallback,
  } as unknown as ConfigService;

  afterEach(() => {
    jest.restoreAllMocks();
  });

  it('returns the name of the user', async () => {
    const fetchSpy = mockFetch(200, {
      id: 1,
      name: 'Leanne Graham',
      username: 'Bret',
    });

    await expect(
      new JsonPlaceholderGateway(config).getUserName('1'),
    ).resolves.toBe('Leanne Graham');
    expect(fetchSpy.mock.calls[0]?.[0]).toBe(
      'http://jsonplaceholder.test/users/1',
    );
  });

  it('returns null when the user does not exist, without retrying', async () => {
    const fetchSpy = mockFetch(404, {});

    await expect(
      new JsonPlaceholderGateway(config).getUserName('9999'),
    ).resolves.toBeNull();
    expect(fetchSpy).toHaveBeenCalledTimes(1);
  });

  it('fails with a clear message when the response is malformed', async () => {
    mockFetch(200, { id: 1, name: 42 });

    await expect(
      new JsonPlaceholderGateway(config).getUserName('1'),
    ).rejects.toThrow(JsonPlaceholderUnavailableException);
  });

  it('reports JSONPlaceholder as unavailable when it cannot be reached', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockRejectedValue(new TypeError('fetch failed'));

    await expect(
      new JsonPlaceholderGateway(config).getUserName('1'),
    ).rejects.toThrow(JsonPlaceholderUnavailableException);
  }, 15_000);
});
