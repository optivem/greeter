package com.mycompany.mygreeter.systemtest.latest.contract.erp;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class ErpRealContractTest extends BaseErpContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}
