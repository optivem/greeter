import { apiTest as test, expect } from './base/BaseE2eTest.js';

test('shouldRejectUserIdThatIsNotANumber', async ({ config }) => {
    const response = await fetch(`${config.myGreeter.backendApiUrl}/api/greetings/abc`);

    expect(response.status).toBe(422);
    const errorData = (await response.json()) as { detail: string; errors?: { field: string; message: string }[] };
    expect(errorData.detail).toContain('The request contains one or more validation errors');
    const userIdError = errorData.errors?.find((e) => e.field === 'userId');
    expect(userIdError?.message).toBe('User id must be a positive integer');
});
