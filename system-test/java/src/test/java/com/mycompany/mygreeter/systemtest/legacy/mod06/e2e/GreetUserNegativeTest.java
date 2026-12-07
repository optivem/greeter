package com.mycompany.mygreeter.systemtest.legacy.mod06.e2e;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.systemtest.legacy.mod06.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserNegativeTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectUserIdThatIsNotANumber() {
        var result = myGreeterDriver.greet(GreetRequest.builder().userId("abc").build());

        assertThatResult(result).isFailure();
        var error = result.getError();
        assertThat(error.getMessage()).isEqualTo("The request contains one or more validation errors");
        assertThat(error.getFields()).anySatisfy(field -> {
            assertThat(field.getField()).isEqualTo("userId");
            assertThat(field.getMessage()).isEqualTo("User id must be a positive integer");
        });
    }
}
