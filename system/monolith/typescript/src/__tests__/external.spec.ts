import { resetExternalCallPolicies } from '../lib/resilience';
import { JsonPlaceholderUnavailableError, getUserName } from '../lib/external';

function mockFetch(status: number, body: unknown) {
  jest.spyOn(global, 'fetch').mockResolvedValue(new Response(JSON.stringify(body), { status }));
}

afterEach(() => {
  jest.restoreAllMocks();
  resetExternalCallPolicies();
});

describe('getUserName', () => {
  it('returns the name of the user', async () => {
    mockFetch(200, { id: 1, name: 'Leanne Graham', username: 'Bret' });
    await expect(getUserName('1')).resolves.toBe('Leanne Graham');
  });

  it('returns null when the user does not exist', async () => {
    mockFetch(404, {});
    await expect(getUserName('9999')).resolves.toBeNull();
  });

  it('fails with a clear message when the response is malformed', async () => {
    mockFetch(200, { id: 1, name: 42 });
    await expect(getUserName('1')).rejects.toThrow('Malformed user 1 response');
  });

  it('reports JSONPlaceholder as unavailable when it answers with an error status', async () => {
    mockFetch(503, {});
    await expect(getUserName('1')).rejects.toThrow(JsonPlaceholderUnavailableError);
  });

  it('reports JSONPlaceholder as unavailable when it cannot be reached', async () => {
    jest.spyOn(global, 'fetch').mockRejectedValue(new TypeError('fetch failed'));
    await expect(getUserName('1')).rejects.toThrow(JsonPlaceholderUnavailableError);
  });

  it('does not retry a 404, which is an answer', async () => {
    const fetchSpy = jest.spyOn(global, 'fetch').mockResolvedValue(new Response('{}', { status: 404 }));
    await getUserName('9999');
    expect(fetchSpy).toHaveBeenCalledTimes(1);
  });
});
