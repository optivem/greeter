package com.mycompany.mygreeter.testkit.dsl.port.when.steps;

import com.mycompany.mygreeter.testkit.dsl.port.when.steps.base.WhenStep;

public interface WhenGreet extends WhenStep {
    WhenGreet withUserId(String userId);
}
