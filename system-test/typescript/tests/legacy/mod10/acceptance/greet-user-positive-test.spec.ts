import { test, forChannels, ChannelType } from './base/BaseAcceptanceTest.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldGreetTheDefaultUser', async ({ scenario }) => {
        await scenario.when().greet().then().shouldSucceed().and().greeting().hasMessage('Hello, Leanne Graham!');
    });

    test('shouldGreetUserByTheNameJsonPlaceholderHas', async ({ scenario }) => {
        await scenario
            .given()
            .user()
            .withId('2')
            .withName('Ervin Howell')
            .when()
            .greet()
            .withUserId('2')
            .then()
            .shouldSucceed()
            .and()
            .greeting()
            .hasMessage('Hello, Ervin Howell!');
    });

});
