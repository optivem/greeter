package com.mycompany.mygreeter.systemtest.latest.contract.tax;

import com.mycompany.mygreeter.systemtest.latest.contract.base.BaseExternalSystemContractTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public abstract class BaseTaxContractTest extends BaseExternalSystemContractTest {
    @Test
    void shouldBeAbleToGetTaxRate() {
        assertDoesNotThrow(() -> scenario
                .then().country("US").hasTaxRateIsPositive());
    }
}
