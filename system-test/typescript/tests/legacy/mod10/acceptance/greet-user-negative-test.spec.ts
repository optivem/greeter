import { test, forChannels, ChannelType } from './base/BaseAcceptanceTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldRejectUnknownUser', async ({ scenario }) => {
        await scenario
            .given()
            .user()
            .withId('9999')
            .thatDoesNotExist()
            .when()
            .greet()
            .withUserId('9999')
            .then()
            .shouldFail()
            .errorMessage('User with id 9999 does not exist');
    });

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
