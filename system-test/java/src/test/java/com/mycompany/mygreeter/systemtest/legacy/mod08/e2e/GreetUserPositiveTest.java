package com.mycompany.mygreeter.systemtest.legacy.mod08.e2e;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.systemtest.legacy.mod08.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class GreetUserPositiveTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetUser() {
        scenario
                .when().greet()
                .then().shouldSucceed()
                .and().greeting()
                    .hasMessage("Hello, Leanne Graham!");
    }
}
