package com.mycompany.mygreeter.testkit.dsl.port.then.steps;

import com.mycompany.mygreeter.testkit.dsl.port.then.steps.base.ThenStep;

public interface ThenGreeting extends ThenStep<ThenGreeting> {
    ThenGreeting hasMessage(String expectedMessage);
}
