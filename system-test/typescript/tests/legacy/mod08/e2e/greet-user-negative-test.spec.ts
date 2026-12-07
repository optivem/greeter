import { test, forChannels, ChannelType } from './base/BaseE2eTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldRejectUserIdThatIsNotANumber', async ({ scenario }) => {
        await scenario
            .when()
            .greet()
            .withUserId('abc')
            .then()
            .shouldFail()
            .errorMessage('The request contains one or more validation errors')
            .fieldErrorMessage('userId', 'User id must be a positive integer');
    });
});
