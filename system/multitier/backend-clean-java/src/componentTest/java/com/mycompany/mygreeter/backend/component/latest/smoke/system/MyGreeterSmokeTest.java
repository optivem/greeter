package com.mycompany.mygreeter.backend.component.latest.smoke.system;

import com.mycompany.mygreeter.backend.BaseComponentTest;
import org.junit.jupiter.api.Test;

class MyGreeterSmokeTest extends BaseComponentTest {

    @Test
    void shouldBeAbleToGoToMyGreeter() {
        scenario.assume().myGreeter().shouldBeRunning();
    }
}
