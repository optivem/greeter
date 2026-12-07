import { uiTest as test, expect } from '../fixtures.js';

test('shouldBeAbleToGoToMyGreeter', async ({ myGreeterPage, myGreeterUiUrl }) => {
    const response = await myGreeterPage.goto(myGreeterUiUrl);
    expect(response?.status()).toBe(200);
});
