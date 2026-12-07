import { uiTest as test, expect } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

test('shouldGreetUser', async ({ myGreeterUiClient, jsonPlaceholderClient }) => {
    const userResult = await jsonPlaceholderClient.getUser('1');
    expect(userResult.success).toBe(true);
    const name = assertThatResult(userResult).getValue().name;

    const pageResult = await myGreeterUiClient.openGreetingPage();
    expect(pageResult.success).toBe(true);
    const greetingPage = assertThatResult(pageResult).getValue();
    await greetingPage.inputUserId('1');
    await greetingPage.clickGreet();

    const notificationResult = await greetingPage.getResult();
    expect(notificationResult.success).toBe(true);
    expect(assertThatResult(notificationResult).getValue()).toBe(`Hello, ${name}!`);
});
