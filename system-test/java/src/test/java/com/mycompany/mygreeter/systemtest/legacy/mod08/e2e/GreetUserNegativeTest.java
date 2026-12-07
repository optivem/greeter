package com.mycompany.mygreeter.systemtest.legacy.mod08.e2e;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.systemtest.legacy.mod08.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

class GreetUserNegativeTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectUserIdThatIsNotANumber() {
        scenario
                .when().greet().withUserId("abc")
                .then().shouldFail()
                    .errorMessage("The request contains one or more validation errors")
                    .fieldErrorMessage("userId", "User id must be a positive integer");
    }
}
