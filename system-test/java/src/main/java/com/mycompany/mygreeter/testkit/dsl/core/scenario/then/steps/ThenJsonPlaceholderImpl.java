package com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps;

import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenJsonPlaceholder;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_USER_ID;

public class ThenJsonPlaceholderImpl implements ThenJsonPlaceholder {
    private final UseCaseDsl app;

    public ThenJsonPlaceholderImpl(UseCaseDsl app) {
        this.app = app;
    }

    @Override
    public ThenJsonPlaceholderImpl isUnavailable() {
        app.jsonPlaceholder().getUser().userId(DEFAULT_USER_ID).execute().shouldFail();
        return this;
    }

    @Override
    public ThenJsonPlaceholderImpl hasNoUser(String userId) {
        app.jsonPlaceholder().getUser().userId(userId).execute().shouldFail();
        return this;
    }

    @Override
    public ThenJsonPlaceholderImpl and() {
        return this;
    }
}
