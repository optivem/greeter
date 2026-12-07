package com.mycompany.mygreeter.systemtest.legacy.mod04.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod04.base.BaseClientTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MyGreeterUiSmokeTest extends BaseClientTest {
    @BeforeEach
    void setUp() {
        setUpMyGreeterUiClient();
    }

    @Test
    void shouldBeAbleToGoToMyGreeter() {
        myGreeterUiClient.openGreetingPage();
        assertTrue(myGreeterUiClient.isPageLoaded());
    }
}


