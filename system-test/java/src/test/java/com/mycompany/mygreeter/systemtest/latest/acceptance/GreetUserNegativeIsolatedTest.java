package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import com.optivem.testing.Isolated;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

@Isolated("takes the shared JSONPlaceholder stub down; parallel runs would find it failing")
class GreetUserNegativeIsolatedTest extends BaseAcceptanceTest {

    @Tag("UC-001.5")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectGreetingWhenJsonPlaceholderIsUnavailable() {
        scenario
                .given().jsonPlaceholder()
                    .unavailable()
                .when().greet()
                .then().shouldFail()
                    .errorMessage("User information can't be retrieved right now");
    }
}
