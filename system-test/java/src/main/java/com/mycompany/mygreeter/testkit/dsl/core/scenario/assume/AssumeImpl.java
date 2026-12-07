package com.mycompany.mygreeter.testkit.dsl.core.scenario.assume;

import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.assume.AssumeStage;
import com.mycompany.mygreeter.testkit.dsl.port.assume.steps.AssumeRunning;

public class AssumeImpl implements AssumeStage {
    private final UseCaseDsl app;

    public AssumeImpl(UseCaseDsl app) {
        this.app = app;
    }

    @Override
    public AssumeRunning myGreeter() {
        return () -> {
            app.myGreeter().goToMyGreeter().execute().shouldSucceed();
            return this;
        };
    }

    @Override
    public AssumeRunning erp() {
        return () -> {
            app.erp().goToErp().execute().shouldSucceed();
            return this;
        };
    }

    @Override
    public AssumeRunning tax() {
        return () -> {
            app.tax().goToTax().execute().shouldSucceed();
            return this;
        };
    }

    @Override
    public AssumeRunning clock() {
        return () -> {
            app.clock().goToClock().execute().shouldSucceed();
            return this;
        };
    }

    @Override
    public AssumeRunning identityProvider() {
        return () -> {
            app.identityProvider().goToIdentityProvider().execute().shouldSucceed();
            return this;
        };
    }
}
