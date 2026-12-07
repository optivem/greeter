package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.clock.usecases.base;

import com.mycompany.mygreeter.testkit.driver.port.external.clock.ClockDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.BaseUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

public abstract class BaseClockUseCase<R, V> extends BaseUseCase<ClockDriver, R, V> {
    protected BaseClockUseCase(ClockDriver driver, UseCaseContext context) {
        super(driver, context);
    }
}
