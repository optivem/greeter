import { test, forChannels, ChannelType } from '../fixtures.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldBeAbleToGoToMyGreeter', async ({ app }) => {
        (await app.myGreeter().goToMyGreeter().execute()).shouldSucceed();
    });
});
