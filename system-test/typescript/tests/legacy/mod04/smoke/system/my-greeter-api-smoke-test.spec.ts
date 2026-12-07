import { apiTest as test, expect } from '../fixtures.js';

test('shouldBeAbleToGoToMyGreeter', async ({ myGreeterApiClient }) => {
    const result = await myGreeterApiClient.health().checkHealth();
    expect(result.success).toBe(true);
});
