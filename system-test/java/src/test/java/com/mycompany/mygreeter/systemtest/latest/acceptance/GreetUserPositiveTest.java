package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import com.optivem.testing.DataSource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

class GreetUserPositiveTest extends BaseAcceptanceTest {
    @Tag("UC-001.1")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetTheDefaultUser() {
        scenario
                .when().greet()
                .then().shouldSucceed()
                .and().greeting()
                    .hasMessage("Hello, Leanne Graham!");
    }

    // Each test that stages a name of its own uses a user id of its own: the stub is shared by the parallel tests.
    @Tag("UC-001.2")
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

    @Tag("UC-001.2")
    @TestTemplate
    @Channel(value = {ChannelType.API}, alsoForFirstRow = ChannelType.UI)
    @DataSource({"3", "Clementine Bauch"})
    @DataSource({"4", "Patricia Lebsack"})
    @DataSource({"5", "Chelsey Dietrich"})
    void shouldGreetUserWithAnyName(String userId, String name) {
        scenario
                .given().user()
                    .withId(userId)
                    .withName(name)
                .when().greet()
                    .withUserId(userId)
                .then().shouldSucceed()
                .and().greeting()
                    .hasMessage("Hello, " + name + "!");
    }
}
