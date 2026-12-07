import type { NextRequest } from 'next/server';
import { GET } from '../app/api/greetings/[userId]/route';
import * as external from '../lib/external';
import * as greetings from '../lib/greetings';

jest.mock('../lib/logger'); // the error responses log what failed; keep the test output clean
jest.mock('../lib/greetings', () => ({
  ...jest.requireActual<typeof greetings>('../lib/greetings'),
  greet: jest.fn(),
}));

const greet = jest.mocked(greetings.greet);
const request = {} as NextRequest;

function call(userId: string) {
  return GET(request, { params: Promise.resolve({ userId }) });
}

afterEach(() => {
  jest.resetAllMocks();
});

describe('GET /api/greetings/{userId}', () => {
  it('answers with the greeting', async () => {
    greet.mockResolvedValue({ message: 'Hello, Leanne Graham!' });

    const response = await call('1');

    expect(response.status).toBe(200);
    await expect(response.json()).resolves.toEqual({ message: 'Hello, Leanne Graham!' });
  });

  it('rejects a user id that is not a number with 422 and the field error', async () => {
    const response = await call('abc');

    expect(response.status).toBe(422);
    expect(response.headers.get('Content-Type')).toBe('application/problem+json');
    const body = (await response.json()) as { detail: string; errors: { field: string; message: string }[] };
    expect(body.detail).toBe('The request contains one or more validation errors');
    expect(body.errors).toEqual([{ field: 'userId', message: 'User id must be a positive integer' }]);
    expect(greet).not.toHaveBeenCalled();
  });

  it('answers 404 for a user JSONPlaceholder does not have', async () => {
    greet.mockResolvedValue(null);

    const response = await call('9999');

    expect(response.status).toBe(404);
    await expect(response.json()).resolves.toMatchObject({ detail: 'User with id 9999 does not exist' });
  });

  it('answers 503 with Retry-After when JSONPlaceholder is unavailable', async () => {
    greet.mockRejectedValue(new external.JsonPlaceholderUnavailableError('down'));

    const response = await call('1');

    expect(response.status).toBe(503);
    expect(response.headers.get('Content-Type')).toBe('application/problem+json');
    expect(Number(response.headers.get('Retry-After'))).toBeGreaterThanOrEqual(1);
    await expect(response.json()).resolves.toMatchObject({ detail: "User information can't be retrieved right now" });
  });

  it('answers 500 without leaking the error for anything else', async () => {
    greet.mockRejectedValue(new Error('connection string with a secret'));

    const response = await call('1');

    expect(response.status).toBe(500);
    expect(JSON.stringify(await response.json())).not.toContain('secret');
  });
});
