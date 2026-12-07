package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;

public class Greet extends BaseMyGreeterUseCase<GreetResponse, GreetVerification> {
    private String userId;

    public Greet(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public Greet userId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public UseCaseResult<GreetResponse, GreetVerification> execute() {
        var request = GreetRequest.builder()
                .userId(userId)
                .build();

        var result = driver.greet(request);

        return new UseCaseResult<>(result, context, GreetVerification::new);
    }
}
