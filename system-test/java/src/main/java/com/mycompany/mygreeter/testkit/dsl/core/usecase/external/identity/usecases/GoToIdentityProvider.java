package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.identity.usecases;

import com.mycompany.mygreeter.testkit.driver.port.external.identity.IdentityProviderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.identity.usecases.base.BaseIdentityProviderUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

public class GoToIdentityProvider extends BaseIdentityProviderUseCase<Void, VoidVerification> {
    public GoToIdentityProvider(IdentityProviderDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<Void, VoidVerification> execute() {
        var result = driver.goToIdentityProvider();
        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, VoidVerification::new);
    }
}
