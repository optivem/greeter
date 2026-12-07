package com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.GreetVerification;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenGreeting;

public class ThenGreetingImpl<R, V extends ResponseVerification<R>>
        extends BaseThenStep<R, V> implements ThenGreeting {
    private final GreetVerification greetVerification;

    public ThenGreetingImpl(UseCaseDsl app, ExecutionResultContext executionResult, V successVerification) {
        super(app, executionResult, successVerification);
        if (!(successVerification instanceof GreetVerification verification)) {
            throw new IllegalStateException("Cannot verify greeting: the executed operation did not greet anyone");
        }
        this.greetVerification = verification;
    }

    @Override
    public ThenGreetingImpl<R, V> hasMessage(String expectedMessage) {
        greetVerification.message(expectedMessage);
        return this;
    }

    @Override
    public ThenGreetingImpl<R, V> and() {
        return this;
    }
}
