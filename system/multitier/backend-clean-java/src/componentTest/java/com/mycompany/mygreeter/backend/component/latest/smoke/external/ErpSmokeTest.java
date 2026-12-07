package com.mycompany.mygreeter.backend.component.latest.smoke.external;

import com.mycompany.mygreeter.backend.BaseComponentTest;
import org.junit.jupiter.api.Test;

class ErpSmokeTest extends BaseComponentTest {

    @Test
    void shouldBeAbleToGoToErp() {
        scenario.assume().erp().shouldBeRunning();
    }
}
