import { test, forChannels, ChannelType } from './base/fixtures.js';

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

    test.eachAlsoFirstRow([
        { userId: '3', userName: 'Clementine Bauch' },
        { userId: '4', userName: 'Patricia Lebsack' },
        { userId: '5', userName: 'Chelsey Dietrich' },
    ])('shouldGreetUserWithAnyName_$userName', async ({ scenario, userId, userName }) => {
        await scenario
            .given()
            .user()
            .withId(userId)
            .withName(userName)
            .when()
            .greet()
            .withUserId(userId)
            .then()
            .shouldSucceed()
            .and()
            .greeting()
            .hasMessage(`Hello, ${userName}!`);
    });
});
