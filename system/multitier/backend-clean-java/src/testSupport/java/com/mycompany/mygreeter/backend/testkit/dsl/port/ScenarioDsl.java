package com.mycompany.mygreeter.backend.testkit.dsl.port;

import com.mycompany.mygreeter.backend.testkit.dsl.port.assume.AssumeStage;
import com.mycompany.mygreeter.backend.testkit.dsl.port.given.GivenStage;
import com.mycompany.mygreeter.backend.testkit.dsl.port.when.WhenStage;

public interface ScenarioDsl {
    AssumeStage assume();

    GivenStage given();

    WhenStage when();
}
