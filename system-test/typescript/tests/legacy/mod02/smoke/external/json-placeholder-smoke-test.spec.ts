import { test, expect } from '@playwright/test';
import { getJsonPlaceholderBaseUrl } from '../../base/BaseRawTest.js';

test('shouldBeAbleToGoToJsonPlaceholder', async () => {
    const response = await fetch(`${getJsonPlaceholderBaseUrl()}/users/1`);
    expect(response.status).toBe(200);
});
