package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.identity.usecases.base;

import com.mycompany.mygreeter.testkit.driver.port.external.identity.IdentityProviderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.BaseUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

public abstract class BaseIdentityProviderUseCase<R, V> extends BaseUseCase<IdentityProviderDriver, R, V> {
    protected BaseIdentityProviderUseCase(IdentityProviderDriver driver, UseCaseContext context) {
        super(driver, context);
    }
}
