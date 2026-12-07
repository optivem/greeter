package com.mycompany.mygreeter.systemtest.legacy.mod04.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod04.base.BaseClientTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

class JsonPlaceholderSmokeTest extends BaseClientTest {
    @BeforeEach
    void setUp() {
        setUpExternalClients();
    }

    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        var result = jsonPlaceholderClient.checkHealth();
        assertThatResult(result).isSuccess();
    }
}
