package com.mycompany.mygreeter.backend.testkit.dsl.port.when.steps;

import com.mycompany.mygreeter.backend.testkit.dsl.port.when.steps.base.WhenStep;

public interface WhenViewOrder extends WhenStep {
    WhenViewOrder withOrderNumber(String orderNumber);
}
