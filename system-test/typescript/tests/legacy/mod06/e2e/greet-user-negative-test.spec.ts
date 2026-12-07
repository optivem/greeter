import { test, expect, forChannels, ChannelType } from './base/BaseE2eTest.js';
import { assertThatResult } from '../../../../src/testkit/common/result-assert.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldRejectUserIdThatIsNotANumber', async ({ myGreeterDriver }) => {
        const result = await myGreeterDriver.greet({ userId: 'abc' });

        expect(result.success).toBe(false);
        const error = assertThatResult(result).getError();
        expect(error.message).toContain('The request contains one or more validation errors');
        expect(error.fieldErrors.find((e) => e.field === 'userId')?.message).toBe('User id must be a positive integer');
    });
});
