package com.mycompany.mygreeter.systemtest.latest.smoke.system;

import com.mycompany.mygreeter.systemtest.latest.base.BaseScenarioDslTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class MyGreeterSmokeTest extends BaseScenarioDslTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldBeAbleToGoToMyGreeter() {
        scenario.assume().myGreeter().shouldBeRunning();
    }
}

