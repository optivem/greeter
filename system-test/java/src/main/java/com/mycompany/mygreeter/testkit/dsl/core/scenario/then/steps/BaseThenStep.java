package com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;

public abstract class BaseThenStep<R, V extends ResponseVerification<R>> {
    protected final UseCaseDsl app;
    protected final ExecutionResultContext executionResult;
    protected final V successVerification;

    protected BaseThenStep(UseCaseDsl app, ExecutionResultContext executionResult, V successVerification) {
        this.app = app;
        this.executionResult = executionResult;
        this.successVerification = successVerification;
    }

    public BaseThenStep<R, V> and() {
        return this;
    }

    // optivem-sample:begin
    public ThenGreetingImpl<R, V> greeting() {
        return new ThenGreetingImpl<>(app, executionResult, successVerification);
    }
    // optivem-sample:end

    public ThenUserImpl user(String userId) {
        var verification = app.jsonPlaceholder().getUser().userId(userId).execute().shouldSucceed();
        return new ThenUserImpl(app, executionResult, verification);
    }
}
