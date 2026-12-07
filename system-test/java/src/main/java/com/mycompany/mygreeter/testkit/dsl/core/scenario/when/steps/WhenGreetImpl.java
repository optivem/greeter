package com.mycompany.mygreeter.testkit.dsl.core.scenario.when.steps;

import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResult;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultBuilder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.GreetVerification;
import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
import com.mycompany.mygreeter.testkit.dsl.port.when.steps.WhenGreet;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_USER_ID;

public class WhenGreetImpl extends BaseWhenStep<GreetResponse, GreetVerification> implements WhenGreet {
    private String userId;

    public WhenGreetImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        super(app, scenario);
        withUserId(DEFAULT_USER_ID);
    }

    @Override
    public WhenGreetImpl withUserId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    protected ExecutionResult<GreetResponse, GreetVerification> execute(UseCaseDsl app) {
        var result = app.myGreeter(ChannelMode.DYNAMIC).greet()
                .userId(userId)
                .execute();

        return new ExecutionResultBuilder<>(result)
                .userId(userId)
                .build();
    }
}
