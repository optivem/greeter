package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserNotFoundRequest;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.base.BaseJsonPlaceholderUseCase;

public class ReturnsUserNotFound extends BaseJsonPlaceholderUseCase<Void, VoidVerification> {
    private String userId;

    public ReturnsUserNotFound(JsonPlaceholderDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public ReturnsUserNotFound userId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public UseCaseResult<Void, VoidVerification> execute() {
        var request = ReturnsUserNotFoundRequest.builder()
                .userId(userId)
                .build();

        var result = driver.returnsUserNotFound(request);

        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, VoidVerification::new);
    }
}
