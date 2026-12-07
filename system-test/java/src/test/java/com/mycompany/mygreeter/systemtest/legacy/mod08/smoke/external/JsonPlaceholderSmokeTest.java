package com.mycompany.mygreeter.systemtest.legacy.mod08.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod08.base.BaseScenarioDslTest;
import org.junit.jupiter.api.Test;

class JsonPlaceholderSmokeTest extends BaseScenarioDslTest {
    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        scenario.assume().jsonPlaceholder().shouldBeRunning();
    }
}
