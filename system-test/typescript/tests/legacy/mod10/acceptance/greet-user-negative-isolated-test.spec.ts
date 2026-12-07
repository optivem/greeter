import { test, forChannels, ChannelType } from './base/BaseAcceptanceTest.js';

test.describe('@isolated', () => {
    test.describe.configure({ mode: 'serial' });

    forChannels(ChannelType.UI, ChannelType.API)(() => {
        test('shouldRejectGreetingWhenJsonPlaceholderIsUnavailable', async ({ scenario }) => {
            await scenario
                .given()
                .jsonPlaceholder()
                .unavailable()
                .when()
                .greet()
                .then()
                .shouldFail()
                .errorMessage("User information can't be retrieved right now");
        });
    });

});
