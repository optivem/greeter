package com.mycompany.mygreeter.testkit.dsl.core.scenario.when.steps;

import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResult;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.then.ThenResultImpl;
import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;

public abstract class BaseWhenStep<R, V extends ResponseVerification<R>> {
    private final UseCaseDsl app;
    private final ScenarioDslImpl scenario;

    protected BaseWhenStep(UseCaseDsl app, ScenarioDslImpl scenario) {
        this.app = app;
        this.scenario = scenario;
    }

    public ThenResultImpl<R, V> then() {
        scenario.markAsExecuted();
        return new ThenResultImpl<>(app, execute(app));
    }

    protected abstract ExecutionResult<R, V> execute(UseCaseDsl app);
}
