package com.mycompany.mygreeter.backend.testkit.dsl.port.then.steps;

import com.mycompany.mygreeter.backend.testkit.dsl.port.then.steps.base.ThenStep;

public interface ThenFailure extends ThenStep<ThenFailure> {
    ThenFailure errorMessage(String expectedMessage);

    ThenFailure fieldErrorMessage(String expectedField, String expectedMessage);
}
