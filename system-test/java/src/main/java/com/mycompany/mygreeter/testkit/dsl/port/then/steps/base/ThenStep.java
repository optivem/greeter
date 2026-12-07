package com.mycompany.mygreeter.testkit.dsl.port.then.steps.base;

import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenGreeting;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenUser;

public interface ThenStep<T> {
    T and();

    /** The greeting the executed operation returned. */
    ThenGreeting greeting();

    ThenUser user(String userId);
}
