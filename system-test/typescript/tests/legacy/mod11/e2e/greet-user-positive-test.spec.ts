import { test, forChannels, ChannelType } from './base/BaseE2eTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldGreetUser', async ({ scenario }) => {
        await scenario.when().greet().then().shouldSucceed().and().greeting().hasMessage('Hello, Leanne Graham!');
    });
});
