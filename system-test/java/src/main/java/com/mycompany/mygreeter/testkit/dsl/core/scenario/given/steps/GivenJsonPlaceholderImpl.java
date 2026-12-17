package com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.GivenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenJsonPlaceholder;

/**
 * JSONPlaceholder's availability fails every call when it is unavailable, whatever users are staged.
 */
public class GivenJsonPlaceholderImpl extends BaseGivenStep implements GivenJsonPlaceholder {
    private boolean unavailable;

    public GivenJsonPlaceholderImpl(GivenImpl given) {
        super(given);
    }

    @Override
    public GivenJsonPlaceholderImpl unavailable() {
        this.unavailable = true;
        return this;
    }

    @Override
    public void execute(UseCaseDsl app) {
        if (unavailable) {
            app.jsonPlaceholder().returnsUnavailable()
                    .execute()
                    .shouldSucceed();
        }
    }
}
