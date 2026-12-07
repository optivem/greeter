import { test, expect, forChannels, ChannelType } from '../fixtures.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldBeAbleToGoToMyGreeter', async ({ myGreeterDriver }) => {
        const result = await myGreeterDriver.goToMyGreeter({});
        expect(result.success).toBe(true);
    });
});
