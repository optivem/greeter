package com.mycompany.mygreeter.systemtest.legacy.mod06.e2e;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserRequest;
import com.mycompany.mygreeter.systemtest.legacy.mod06.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserPositiveTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetUser() {
        var getUserResult = jsonPlaceholderDriver.getUser(GetUserRequest.builder().userId("1").build());
        assertThatResult(getUserResult).isSuccess();
        var name = getUserResult.getValue().getName();

        var greetResult = myGreeterDriver.greet(GreetRequest.builder().userId("1").build());

        assertThatResult(greetResult).isSuccess();
        assertThat(greetResult.getValue().getMessage()).isEqualTo("Hello, " + name + "!");
    }
}
