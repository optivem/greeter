package com.mycompany.mygreeter.testkit.dsl.port.then.steps;

import com.mycompany.mygreeter.testkit.dsl.port.then.steps.base.ThenStep;

public interface ThenUser extends ThenStep<ThenUser> {
    ThenUser hasUserId(String expectedUserId);

    ThenUser hasName(String expectedName);
}
