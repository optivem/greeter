package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.UNKNOWN_USER_ID;

class GreetUserNegativeTest extends BaseAcceptanceTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectUnknownUser() {
        scenario
                .given().user()
                    .withId(UNKNOWN_USER_ID)
                    .thatDoesNotExist()
                .when().greet()
                    .withUserId(UNKNOWN_USER_ID)
                .then().shouldFail()
                    .errorMessage("User with id " + UNKNOWN_USER_ID + " does not exist");
    }

    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectUserIdThatIsNotANumber() {
        scenario
                .when().greet()
                    .withUserId("abc")
                .then().shouldFail()
                    .errorMessage("The request contains one or more validation errors")
                    .fieldErrorMessage("userId", "User id must be a positive integer");
    }
}
