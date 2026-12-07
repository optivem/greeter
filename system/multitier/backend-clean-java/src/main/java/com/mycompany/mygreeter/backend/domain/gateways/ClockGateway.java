package com.mycompany.mygreeter.backend.domain.gateways;

import java.time.Instant;

public interface ClockGateway {

    Instant getCurrentTime();
}
