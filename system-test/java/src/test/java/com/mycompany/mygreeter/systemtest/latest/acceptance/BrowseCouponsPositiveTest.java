package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class BrowseCouponsPositiveTest extends BaseAcceptanceTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldBeAbleToBrowseCoupons() {
        scenario
                .when().browseCoupons()
                .then().shouldSucceed();
    }
}
