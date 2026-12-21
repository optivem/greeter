package com.mycompany.mygreeter.testkit.dsl.port.then.steps.base;

// optivem-sample:begin
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenGreeting;
// optivem-sample:end
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenUser;

public interface ThenStep<T> {
    T and();

    // optivem-sample:begin
    /** The greeting the executed operation returned. */
    ThenGreeting greeting();
    // optivem-sample:end

    ThenUser user(String userId);
}
