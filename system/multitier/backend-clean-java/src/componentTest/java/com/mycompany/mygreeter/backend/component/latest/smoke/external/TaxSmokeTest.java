package com.mycompany.mygreeter.backend.component.latest.smoke.external;

import com.mycompany.mygreeter.backend.BaseComponentTest;
import org.junit.jupiter.api.Test;

class TaxSmokeTest extends BaseComponentTest {

    @Test
    void shouldBeAbleToGoToTax() {
        scenario.assume().tax().shouldBeRunning();
    }
}
