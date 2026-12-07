package com.mycompany.mygreeter.testkit.driver.port.external.clock;

import com.mycompany.mygreeter.testkit.driver.port.external.clock.dtos.GetTimeResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.clock.dtos.ReturnsTimeRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.clock.dtos.error.ClockErrorResponse;
import com.mycompany.mygreeter.testkit.common.Result;

public interface ClockDriver extends AutoCloseable {
    Result<Void, ClockErrorResponse> goToClock();
    Result<GetTimeResponse, ClockErrorResponse> getTime();
    Result<Void, ClockErrorResponse> returnsTime(ReturnsTimeRequest request);
}
