package com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance;

import com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class GreetUserNegativeTest extends BaseAcceptanceTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectUnknownUser() {
        scenario
                .given().user()
                    .withId("9999")
                    .thatDoesNotExist()
                .when().greet()
                    .withUserId("9999")
                .then().shouldFail()
                    .errorMessage("User with id 9999 does not exist");
    }
}
