package com.mycompany.mygreeter.systemtest.legacy.mod07.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod07.base.BaseUseCaseDslTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class MyGreeterSmokeTest extends BaseUseCaseDslTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldBeAbleToGoToMyGreeter() {
        app.myGreeter().goToMyGreeter()
                .execute()
                .shouldSucceed();
    }
}

