package com.mycompany.mygreeter.testkit.dsl.port.when.steps;

import com.mycompany.mygreeter.testkit.dsl.port.when.steps.base.WhenStep;

public interface WhenDeliverOrder extends WhenStep {
    WhenDeliverOrder withOrderNumber(String orderNumber);
}
