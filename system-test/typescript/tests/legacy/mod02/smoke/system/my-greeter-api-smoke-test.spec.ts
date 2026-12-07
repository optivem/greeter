import { test, expect } from '@playwright/test';
import { getMyGreeterApiBaseUrl } from '../../base/BaseRawTest.js';

test('shouldBeAbleToGoToMyGreeter', async () => {
    const response = await fetch(`${getMyGreeterApiBaseUrl()}/health`);
    expect(response.status).toBe(200);
});
