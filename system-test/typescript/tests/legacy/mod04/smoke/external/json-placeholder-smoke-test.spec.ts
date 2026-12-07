import { apiTest as test, expect } from '../fixtures.js';

test('shouldBeAbleToGoToJsonPlaceholder', async ({ jsonPlaceholderClient }) => {
    const result = await jsonPlaceholderClient.checkHealth();
    expect(result.success).toBe(true);
});
