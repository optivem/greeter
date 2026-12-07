package com.mycompany.mygreeter.systemtest.latest.contract.jsonplaceholder;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class JsonPlaceholderRealContractTest extends JsonPlaceholderBaseContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}
