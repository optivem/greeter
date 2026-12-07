import { apiTest as test, expect } from '../fixtures.js';

test('shouldBeAbleToGoToMyGreeter', async ({ myGreeterApiClient }) => {
    const result = await myGreeterApiClient.health().checkReadiness();
    expect(result.success).toBe(true);
});
