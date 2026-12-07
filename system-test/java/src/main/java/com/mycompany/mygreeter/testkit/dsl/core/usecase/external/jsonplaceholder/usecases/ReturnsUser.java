package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserRequest;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.base.BaseJsonPlaceholderUseCase;

public class ReturnsUser extends BaseJsonPlaceholderUseCase<Void, VoidVerification> {
    private String userId;
    private String name;

    public ReturnsUser(JsonPlaceholderDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public ReturnsUser userId(String userId) {
        this.userId = userId;
        return this;
    }

    public ReturnsUser name(String name) {
        this.name = name;
        return this;
    }

    @Override
    public UseCaseResult<Void, VoidVerification> execute() {
        var request = ReturnsUserRequest.builder()
                .userId(userId)
                .name(name)
                .build();

        var result = driver.returnsUser(request);

        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, VoidVerification::new);
    }
}
