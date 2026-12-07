package com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps;

import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.GivenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenJsonPlaceholder;

/**
 * JSONPlaceholder's availability; an unavailable JSONPlaceholder fails every call, and a slow one answers every
 * call only after the system's outbound timeout, whatever users are staged.
 */
public class GivenJsonPlaceholderImpl extends BaseGivenStep implements GivenJsonPlaceholder {
    private boolean unavailable;
    private boolean slow;

    public GivenJsonPlaceholderImpl(GivenImpl given) {
        super(given);
    }

    @Override
    public GivenJsonPlaceholderImpl unavailable() {
        this.unavailable = true;
        return this;
    }

    @Override
    public GivenJsonPlaceholderImpl slow() {
        this.slow = true;
        return this;
    }

    @Override
    public void execute(UseCaseDsl app) {
        if (slow) {
            app.jsonPlaceholder().returnsSlow()
                    .execute()
                    .shouldSucceed();
        }
        if (unavailable) {
            app.jsonPlaceholder().returnsUnavailable()
                    .execute()
                    .shouldSucceed();
        }
    }
}
