import { test, expect, forChannels, ChannelType } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldGreetUser', async ({ myGreeterDriver, jsonPlaceholderDriver }) => {
        const userResult = await jsonPlaceholderDriver.getUser({ userId: '1' });
        expect(userResult.success).toBe(true);
        const name = assertThatResult(userResult).getValue().name;

        const result = await myGreeterDriver.greet({ userId: '1' });

        expect(result.success).toBe(true);
        expect(assertThatResult(result).getValue().message).toBe(`Hello, ${name}!`);
    });
});
