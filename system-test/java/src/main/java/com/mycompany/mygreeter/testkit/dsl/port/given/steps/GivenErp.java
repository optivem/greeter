package com.mycompany.mygreeter.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.base.GivenStep;

public interface GivenErp extends GivenStep {
    GivenErp unavailable();

    GivenErp slow();
}
