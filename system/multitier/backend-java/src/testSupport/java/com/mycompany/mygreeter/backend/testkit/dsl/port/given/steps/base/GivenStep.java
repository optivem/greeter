package com.mycompany.mygreeter.backend.testkit.dsl.port.given.steps.base;

import com.mycompany.mygreeter.backend.testkit.dsl.port.given.GivenStage;
import com.mycompany.mygreeter.backend.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.backend.testkit.dsl.port.when.WhenStage;

public interface GivenStep {
    GivenStage and();

    WhenStage when();

    ThenStage then();
}
