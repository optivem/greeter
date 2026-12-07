package com.mycompany.mygreeter.systemtest.legacy.mod11.contract.clock;

import com.mycompany.mygreeter.systemtest.legacy.mod11.contract.base.BaseExternalSystemContractTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public abstract class BaseClockContractTest extends BaseExternalSystemContractTest {
    @Test
    void shouldBeAbleToGetTime() {
        assertDoesNotThrow(() -> scenario
                .given()
                .then().clock().hasTime());
    }
}
