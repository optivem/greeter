package com.mycompany.mygreeter.systemtest.legacy.mod11.contract.clock;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class ClockRealContractTest extends BaseClockContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}



