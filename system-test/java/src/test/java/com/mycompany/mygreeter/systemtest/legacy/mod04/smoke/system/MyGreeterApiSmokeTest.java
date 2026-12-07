package com.mycompany.mygreeter.systemtest.legacy.mod04.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod04.base.BaseClientTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

class MyGreeterApiSmokeTest extends BaseClientTest {
    @BeforeEach
    void setUp() {
        setUpMyGreeterApiClient();
    }

    @Test
    void shouldBeAbleToGoToMyGreeter() {
        var result = myGreeterApiClient.health().checkHealth();
        assertThatResult(result).isSuccess();
    }
}


