import { apiTest as test, expect } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

test('shouldGreetUser', async ({ myGreeterApiClient, jsonPlaceholderClient }) => {
    const userResult = await jsonPlaceholderClient.getUser('1');
    expect(userResult.success).toBe(true);
    const name = assertThatResult(userResult).getValue().name;

    const result = await myGreeterApiClient.greetings().greet('1');

    expect(result.success).toBe(true);
    expect(assertThatResult(result).getValue().message).toBe(`Hello, ${name}!`);
});
