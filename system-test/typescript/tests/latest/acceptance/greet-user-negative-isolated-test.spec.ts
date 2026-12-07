import { test, forChannels, ChannelType } from './base/fixtures.js';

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

    forChannels(ChannelType.API)(() => {
        test('shouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsDown', async ({ scenario }) => {
            await scenario
                .given()
                .jsonPlaceholder()
                .unavailable()
                .when()
                .greet()
                .then()
                .shouldFail()
                .serviceUnavailable()
                .failedWithinSeconds(5);
        });

        test('shouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsSlow', async ({ scenario }) => {
            await scenario
                .given()
                .jsonPlaceholder()
                .slow()
                .when()
                .greet()
                .then()
                .shouldFail()
                .serviceUnavailable()
                .failedWithinSeconds(12);
        });
    });
});
