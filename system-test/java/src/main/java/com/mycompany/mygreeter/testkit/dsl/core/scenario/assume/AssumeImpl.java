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
    public AssumeRunning jsonPlaceholder() {
        return () -> {
            app.jsonPlaceholder().goToJsonPlaceholder().execute().shouldSucceed();
            return this;
        };
    }
}
