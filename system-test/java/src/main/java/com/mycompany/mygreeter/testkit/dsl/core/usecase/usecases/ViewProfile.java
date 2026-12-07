package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;

public class ViewProfile extends BaseMyGreeterUseCase<ViewProfileResponse, ViewProfileVerification> {
    private String whenAskedToSignIn;

    public ViewProfile(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    /** A visitor asked to sign in signs in as the customer (UI only). */
    public ViewProfile signInWhenAsked() {
        this.whenAskedToSignIn = ViewProfileRequest.SIGN_IN;
        return this;
    }

    @Override
    public UseCaseResult<ViewProfileResponse, ViewProfileVerification> execute() {
        var result = driver.viewProfile(ViewProfileRequest.builder().whenAskedToSignIn(whenAskedToSignIn).build());
        return new UseCaseResult<>(result, context, ViewProfileVerification::new);
    }
}
