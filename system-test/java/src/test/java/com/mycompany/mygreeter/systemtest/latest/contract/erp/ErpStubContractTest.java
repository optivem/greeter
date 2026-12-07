package com.mycompany.mygreeter.systemtest.latest.contract.erp;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class ErpStubContractTest extends BaseErpContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }
}
