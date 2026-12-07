import { test, forChannels, ChannelType } from '../../base/BaseScenarioDslTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldBeAbleToGoToMyGreeter', async ({ scenario }) => {
        await scenario.assume().myGreeter().shouldBeRunning();
    });
});
