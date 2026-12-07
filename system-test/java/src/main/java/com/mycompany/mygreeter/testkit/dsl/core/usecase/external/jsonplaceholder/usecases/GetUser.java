package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.base.BaseJsonPlaceholderUseCase;

public class GetUser extends BaseJsonPlaceholderUseCase<GetUserResponse, GetUserVerification> {
    private String userId;

    public GetUser(JsonPlaceholderDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public GetUser userId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public UseCaseResult<GetUserResponse, GetUserVerification> execute() {
        var request = GetUserRequest.builder()
                .userId(userId)
                .build();

        var result = driver.getUser(request);

        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, GetUserVerification::new);
    }
}
