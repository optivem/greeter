import { uiTest as test, expect } from './base/BaseE2eTest.js';

const TIMEOUT = 30_000;

test('shouldRejectUserIdThatIsNotANumber', async ({ config, myGreeterPage }) => {
    await myGreeterPage.goto(config.myGreeter.frontendUrl);
    await myGreeterPage.locator('[aria-label="User Id"]').fill('abc', { timeout: TIMEOUT });
    await myGreeterPage.locator('[aria-label="Greet"]').click({ timeout: TIMEOUT });

    const notification = myGreeterPage.locator("[role='alert'].notification.error");
    await notification.waitFor({ state: 'visible', timeout: TIMEOUT });
    expect(await notification.locator('.error-message').textContent()).toContain('The request contains one or more validation errors');
    expect(await notification.locator('.field-error').allTextContents()).toContain('userId: User id must be a positive integer');
});
