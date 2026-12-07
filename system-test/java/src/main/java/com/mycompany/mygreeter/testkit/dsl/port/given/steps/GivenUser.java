package com.mycompany.mygreeter.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.base.GivenStep;

/**
 * A JSONPlaceholder user. Stubs are shared by the tests running in parallel, so a test that stages a name of
 * its own uses a user id of its own.
 */
public interface GivenUser extends GivenStep {
    GivenUser withId(String userId);

    GivenUser withName(String name);

    /** The user is unknown to JSONPlaceholder (404). */
    GivenUser thatDoesNotExist();
}
