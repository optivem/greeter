package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.CheckAccessibilityResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;

/** Runs axe on the page the last step left open (FT Step 4). UI channel only. */
public class CheckAccessibility extends BaseMyGreeterUseCase<CheckAccessibilityResponse, CheckAccessibilityVerification> {
    public CheckAccessibility(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<CheckAccessibilityResponse, CheckAccessibilityVerification> execute() {
        var result = driver.checkAccessibility(CheckAccessibilityRequest.builder().build());
        return new UseCaseResult<>(result, context, CheckAccessibilityVerification::new);
    }
}
