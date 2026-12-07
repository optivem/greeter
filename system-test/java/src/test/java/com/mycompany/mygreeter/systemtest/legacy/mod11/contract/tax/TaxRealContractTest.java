package com.mycompany.mygreeter.systemtest.legacy.mod11.contract.tax;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class TaxRealContractTest extends BaseTaxContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}
