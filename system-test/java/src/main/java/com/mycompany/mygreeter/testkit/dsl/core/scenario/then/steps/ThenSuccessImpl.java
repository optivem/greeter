package com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps;

import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultContext;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenSuccess;

public class ThenSuccessImpl<R, V extends ResponseVerification<R>>
        extends BaseThenStep<R, V> implements ThenSuccess {

    public ThenSuccessImpl(UseCaseDsl app, ExecutionResultContext executionResult, V successVerification) {
        super(app, executionResult, successVerification);
    }

    @Override
    public ThenSuccessImpl<R, V> and() {
        return this;
    }
}




