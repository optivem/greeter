import { test, forChannels, ChannelType } from './base/BaseE2eTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldGreetUser', async ({ app }) => {
        const user = (await app.jsonPlaceholder().getUser().userId('1').execute()).shouldSucceed();
        user.userId('1');

        (await app.myGreeter().greet().userId('1').execute()).shouldSucceed().message('Hello, Leanne Graham!');
    });
});
