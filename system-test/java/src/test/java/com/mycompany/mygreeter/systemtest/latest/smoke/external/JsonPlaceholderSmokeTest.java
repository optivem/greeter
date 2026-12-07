package com.mycompany.mygreeter.systemtest.latest.smoke.external;

import com.mycompany.mygreeter.systemtest.latest.base.BaseScenarioDslTest;
import org.junit.jupiter.api.Test;

class JsonPlaceholderSmokeTest extends BaseScenarioDslTest {
    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        scenario.assume().jsonPlaceholder().shouldBeRunning();
    }
}
