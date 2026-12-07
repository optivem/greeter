package com.mycompany.mygreeter.systemtest.legacy.mod05.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod05.base.BaseDriverTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

class JsonPlaceholderSmokeTest extends BaseDriverTest {
    @BeforeEach
    void setUp() {
        setUpExternalDrivers();
    }

    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        var result = jsonPlaceholderDriver.goToJsonPlaceholder();
        assertThatResult(result).isSuccess();
    }
}
