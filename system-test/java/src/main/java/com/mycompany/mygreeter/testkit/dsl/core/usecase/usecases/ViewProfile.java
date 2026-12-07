package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;

public class ViewProfile extends BaseMyGreeterUseCase<ViewProfileResponse, ViewProfileVerification> {
    public ViewProfile(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<ViewProfileResponse, ViewProfileVerification> execute() {
        var result = driver.viewProfile(ViewProfileRequest.builder().build());
        return new UseCaseResult<>(result, context, ViewProfileVerification::new);
    }
}
