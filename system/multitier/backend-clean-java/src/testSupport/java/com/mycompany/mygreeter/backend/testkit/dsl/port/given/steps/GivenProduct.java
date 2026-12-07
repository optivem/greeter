package com.mycompany.mygreeter.backend.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.backend.testkit.dsl.port.given.steps.base.GivenStep;

public interface GivenProduct extends GivenStep {
    GivenProduct withSku(String sku);

    GivenProduct withUnitPrice(String unitPrice);

    GivenProduct doesNotExist();
}
