package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.BaseUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

public abstract class BaseMyGreeterUseCase<R, V> extends BaseUseCase<MyGreeterDriver, R, V> {
    protected BaseMyGreeterUseCase(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }
}



