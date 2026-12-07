package com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.GetUserVerification;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenUser;

public class ThenUserImpl extends BaseThenStep<Void, VoidVerification> implements ThenUser {
    private final GetUserVerification verification;

    public ThenUserImpl(UseCaseDsl app, ExecutionResultContext executionResult, GetUserVerification verification) {
        super(app, executionResult, null);
        this.verification = verification;
    }

    @Override
    public ThenUserImpl hasUserId(String expectedUserId) {
        verification.userId(expectedUserId);
        return this;
    }

    @Override
    public ThenUserImpl hasName(String expectedName) {
        verification.name(expectedName);
        return this;
    }

    @Override
    public ThenUserImpl and() {
        return this;
    }
}
