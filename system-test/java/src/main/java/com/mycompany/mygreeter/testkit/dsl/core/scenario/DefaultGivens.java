package com.mycompany.mygreeter.testkit.dsl.core.scenario;

import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.*;

/**
 * Single owner of "which default givens are present". Values come only from ScenarioDefaults;
 * each default is created at most once per scenario.
 */
public class DefaultGivens {
    private final UseCaseDsl app;
    private boolean hasUser;

    public DefaultGivens(UseCaseDsl app) {
        this.app = app;
    }

    public void markUser() {
        hasUser = true;
    }

    /** Creates the missing defaults that something depends on: a When step that acts needs a user to greet. */
    public void ensure(boolean whenStepRuns) {
        if (whenStepRuns && !hasUser) {
            app.jsonPlaceholder().returnsUser()
                    .userId(DEFAULT_USER_ID)
                    .name(DEFAULT_USER_NAME)
                    .execute()
                    .shouldSucceed();
            hasUser = true;
        }
    }
}
