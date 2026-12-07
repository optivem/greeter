package com.mycompany.mygreeter.testkit.dsl.port;

import com.mycompany.mygreeter.testkit.dsl.port.assume.AssumeStage;
import com.mycompany.mygreeter.testkit.dsl.port.given.GivenStage;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.testkit.dsl.port.when.WhenStage;

public interface ScenarioDsl {
    AssumeStage assume();

    GivenStage given();

    WhenStage when();

    ThenStage then();
}