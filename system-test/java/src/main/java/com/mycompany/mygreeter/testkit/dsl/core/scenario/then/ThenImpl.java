package com.mycompany.mygreeter.testkit.dsl.core.scenario.then;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultContext;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps.ThenJsonPlaceholderImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.then.steps.ThenUserImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenJsonPlaceholder;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenUser;

public class ThenImpl implements ThenStage {
    protected final UseCaseDsl app;

    public ThenImpl(UseCaseDsl app) {
        this.app = app;
    }

    @Override
    public ThenJsonPlaceholder jsonPlaceholder() {
        return new ThenJsonPlaceholderImpl(app);
    }

    @Override
    public ThenUser user(String userId) {
        var verification = app.jsonPlaceholder().getUser().userId(userId).execute().shouldSucceed();
        return new ThenUserImpl(app, ExecutionResultContext.empty(), verification);
    }
}
