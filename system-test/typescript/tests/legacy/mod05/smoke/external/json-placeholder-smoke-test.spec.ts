import { apiTest as test, expect } from '../fixtures.js';

test('shouldBeAbleToGoToJsonPlaceholder', async ({ jsonPlaceholderDriver }) => {
    const result = await jsonPlaceholderDriver.goToJsonPlaceholder();
    expect(result.success).toBe(true);
});
