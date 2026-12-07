package com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.GivenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenUser;

public class GivenUserImpl extends BaseGivenStep implements GivenUser {
    private String userId;
    private String name;
    private boolean doesNotExist;

    public GivenUserImpl(GivenImpl given) {
        super(given);
        withId(ScenarioDefaults.DEFAULT_USER_ID);
        withName(ScenarioDefaults.DEFAULT_USER_NAME);
    }

    @Override
    public GivenUserImpl withId(String userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public GivenUserImpl withName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public GivenUserImpl thatDoesNotExist() {
        this.doesNotExist = true;
        return this;
    }

    @Override
    public void execute(UseCaseDsl app) {
        if (doesNotExist) {
            app.jsonPlaceholder().returnsUserNotFound()
                    .userId(userId)
                    .execute()
                    .shouldSucceed();
            return;
        }

        app.jsonPlaceholder().returnsUser()
                .userId(userId)
                .name(name)
                .execute()
                .shouldSucceed();
    }
}
