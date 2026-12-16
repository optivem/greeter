import { test, forChannels, ChannelType } from './base/fixtures.js';
import { criteria } from '../../commons/criteria.js';

test.describe('@isolated', () => {
    test.describe.configure({ mode: 'serial' });

    forChannels(ChannelType.UI, ChannelType.API)(() => {
        test('shouldRejectGreetingWhenJsonPlaceholderIsUnavailable', criteria('UC-001.5'), async ({ scenario }) => {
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
