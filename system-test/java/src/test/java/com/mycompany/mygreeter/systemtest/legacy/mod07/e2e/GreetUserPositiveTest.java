package com.mycompany.mygreeter.systemtest.legacy.mod07.e2e;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.systemtest.legacy.mod07.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.*;

class GreetUserPositiveTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldGreetUser() {
        app.myGreeter().greet().userId(USER_ID).execute()
                .shouldSucceed()
                .message(GREETING);
    }
}
