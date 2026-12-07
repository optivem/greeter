package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.base;

import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.BaseUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

public abstract class BaseJsonPlaceholderUseCase<R, V> extends BaseUseCase<JsonPlaceholderDriver, R, V> {
    protected BaseJsonPlaceholderUseCase(JsonPlaceholderDriver driver, UseCaseContext context) {
        super(driver, context);
    }
}
