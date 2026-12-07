package com.mycompany.mygreeter.systemtest.legacy.mod06.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod06.base.BaseChannelDriverTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

class MyGreeterSmokeTest extends BaseChannelDriverTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldBeAbleToGoToMyGreeter() {
        var result = myGreeterDriver.goToMyGreeter(GoToMyGreeterRequest.builder().build());
        assertThatResult(result).isSuccess();
    }
}

