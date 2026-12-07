package com.mycompany.mygreeter.testkit.dsl.port.then.steps;

public interface ThenJsonPlaceholder {
    /** Every JSONPlaceholder call fails: asking it for a user gets an error instead of the user. */
    ThenJsonPlaceholder isUnavailable();

    /** JSONPlaceholder has no user with this id: asking for it gets an error instead of a user. */
    ThenJsonPlaceholder hasNoUser(String userId);

    ThenJsonPlaceholder and();
}
