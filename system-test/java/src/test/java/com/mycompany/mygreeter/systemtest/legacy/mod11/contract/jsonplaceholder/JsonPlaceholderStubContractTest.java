package com.mycompany.mygreeter.systemtest.legacy.mod11.contract.jsonplaceholder;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class JsonPlaceholderStubContractTest extends JsonPlaceholderBaseContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }
}
