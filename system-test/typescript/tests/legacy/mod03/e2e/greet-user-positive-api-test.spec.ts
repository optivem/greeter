import { apiTest as test, expect } from './base/BaseE2eTest.js';

test('shouldGreetUser', async ({ config }) => {
    const userResponse = await fetch(`${config.externalSystems.jsonPlaceholder.url}/users/1`);
    expect(userResponse.status).toBe(200);
    const user = (await userResponse.json()) as { name: string };

    const response = await fetch(`${config.myGreeter.backendApiUrl}/api/greetings/1`);

    expect(response.status).toBe(200);
    const greeting = (await response.json()) as { message: string };
    expect(greeting.message).toBe(`Hello, ${user.name}!`);
});
