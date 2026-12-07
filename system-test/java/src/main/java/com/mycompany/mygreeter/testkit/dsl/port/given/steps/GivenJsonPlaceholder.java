package com.mycompany.mygreeter.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.base.GivenStep;

public interface GivenJsonPlaceholder extends GivenStep {
    GivenJsonPlaceholder unavailable();

    GivenJsonPlaceholder slow();
}
