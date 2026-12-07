package com.mycompany.mygreeter.systemtest.legacy.mod06.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod06.base.BaseChannelDriverTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

class JsonPlaceholderSmokeTest extends BaseChannelDriverTest {
    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        var result = jsonPlaceholderDriver.goToJsonPlaceholder();
        assertThatResult(result).isSuccess();
    }
}
