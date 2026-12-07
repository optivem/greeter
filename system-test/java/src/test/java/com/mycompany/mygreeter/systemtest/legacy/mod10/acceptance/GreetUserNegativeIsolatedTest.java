package com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance;

import com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import com.optivem.testing.Isolated;
import org.junit.jupiter.api.TestTemplate;

@Isolated
class GreetUserNegativeIsolatedTest extends BaseAcceptanceTest {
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
