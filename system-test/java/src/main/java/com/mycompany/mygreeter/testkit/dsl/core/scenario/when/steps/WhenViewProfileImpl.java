package com.mycompany.mygreeter.testkit.dsl.core.scenario.when.steps;

import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewProfileResponse;
import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResult;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultBuilder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ViewProfileVerification;
import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
import com.mycompany.mygreeter.testkit.dsl.port.when.steps.WhenViewProfile;

public class WhenViewProfileImpl extends BaseWhenStep<ViewProfileResponse, ViewProfileVerification> implements WhenViewProfile {
    private boolean signInWhenAsked;

    public WhenViewProfileImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        super(app, scenario);
    }

    @Override
    public WhenViewProfileImpl withSignInWhenAsked() {
        this.signInWhenAsked = true;
        return this;
    }

    @Override
    protected ExecutionResult<ViewProfileResponse, ViewProfileVerification> execute(UseCaseDsl app) {
        var viewProfile = app.myGreeter(ChannelMode.DYNAMIC).viewProfile();
        if (signInWhenAsked) {
            viewProfile.signInWhenAsked();
        }
        var result = viewProfile.execute();
        return new ExecutionResultBuilder<>(result).build();
    }
}
