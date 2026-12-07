package com.mycompany.mygreeter.systemtest.latest.contract.tax;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public class TaxRealContractTest extends BaseTaxContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}
