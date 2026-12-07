import { uiTest as test, expect } from './base/BaseE2eTest.js';

const TIMEOUT = 30_000;

test('shouldGreetUser', async ({ config, myGreeterPage }) => {
    const userResponse = await fetch(`${config.externalSystems.jsonPlaceholder.url}/users/1`);
    expect(userResponse.status).toBe(200);
    const user = (await userResponse.json()) as { name: string };

    await myGreeterPage.goto(config.myGreeter.frontendUrl);
    await myGreeterPage.locator('[aria-label="User Id"]').fill('1', { timeout: TIMEOUT });
    await myGreeterPage.locator('[aria-label="Greet"]').click({ timeout: TIMEOUT });

    const notification = myGreeterPage.locator("[role='alert'].notification.success");
    await notification.waitFor({ state: 'visible', timeout: TIMEOUT });
    expect((await notification.textContent())?.trim()).toBe(`Hello, ${user.name}!`);
});
