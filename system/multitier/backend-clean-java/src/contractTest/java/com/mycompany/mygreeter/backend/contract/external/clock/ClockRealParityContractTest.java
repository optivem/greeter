package com.mycompany.mygreeter.backend.contract.external.clock;

import com.mycompany.mygreeter.backend.backendtest.configuration.ExternalSystemMode;
import com.mycompany.mygreeter.backend.contract.external.ExternalSystemSimulator;
import com.mycompany.mygreeter.backend.domain.gateways.ClockGateway;
import com.mycompany.mygreeter.backend.infrastructure.external.clock.HttpClockGateway;

class ClockRealParityContractTest extends BaseClockTimeParityContractTest {

    private static final String BASE_URL = ExternalSystemSimulator.baseUrl("/clock");

    private final ClockGateway clockGateway =
            new HttpClockGateway(ExternalSystemMode.STUB.propertyValue(), BASE_URL);

    @Override
    protected ClockGateway clockGateway() {
        return clockGateway;
    }
}
