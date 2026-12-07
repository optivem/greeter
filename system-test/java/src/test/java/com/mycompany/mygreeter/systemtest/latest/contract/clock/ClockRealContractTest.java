package com.mycompany.mygreeter.systemtest.latest.contract.clock;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

class ClockRealContractTest extends BaseClockContractTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}
