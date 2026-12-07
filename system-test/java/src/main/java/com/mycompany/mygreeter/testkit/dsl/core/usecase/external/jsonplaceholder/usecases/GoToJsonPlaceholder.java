package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.base.BaseJsonPlaceholderUseCase;

public class GoToJsonPlaceholder extends BaseJsonPlaceholderUseCase<Void, VoidVerification> {
    public GoToJsonPlaceholder(JsonPlaceholderDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<Void, VoidVerification> execute() {
        var result = driver.goToJsonPlaceholder();
        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, VoidVerification::new);
    }
}
