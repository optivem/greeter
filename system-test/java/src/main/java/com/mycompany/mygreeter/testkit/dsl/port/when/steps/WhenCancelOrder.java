package com.mycompany.mygreeter.testkit.dsl.port.when.steps;

import com.mycompany.mygreeter.testkit.dsl.port.when.steps.base.WhenStep;

public interface WhenCancelOrder extends WhenStep {
    WhenCancelOrder withOrderNumber(String orderNumber);
}
