package com.mycompany.mygreeter.systemtest.latest.contract.jsonplaceholder;

import com.mycompany.mygreeter.systemtest.latest.contract.base.BaseExternalSystemContractTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import com.optivem.testing.Isolated;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@Isolated
class JsonPlaceholderStubIsolatedContractTest extends BaseExternalSystemContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }

    @Test
    void shouldBeUnavailableWhenConfiguredUnavailable() {
        assertDoesNotThrow(() -> scenario
                .given().jsonPlaceholder().unavailable()
                .then().jsonPlaceholder().isUnavailable());
    }
}
