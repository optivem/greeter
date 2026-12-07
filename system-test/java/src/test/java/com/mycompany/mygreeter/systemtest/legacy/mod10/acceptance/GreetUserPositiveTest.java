package com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance;

import com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class GreetUserPositiveTest extends BaseAcceptanceTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetTheDefaultUser() {
        scenario
                .when().greet()
                .then().shouldSucceed()
                .and().greeting()
                    .hasMessage("Hello, Leanne Graham!");
    }

    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetUserByTheNameJsonPlaceholderHas() {
        scenario
                .given().user()
                    .withId("2")
                    .withName("Ervin Howell")
                .when().greet()
                    .withUserId("2")
                .then().shouldSucceed()
                .and().greeting()
                    .hasMessage("Hello, Ervin Howell!");
    }
}
