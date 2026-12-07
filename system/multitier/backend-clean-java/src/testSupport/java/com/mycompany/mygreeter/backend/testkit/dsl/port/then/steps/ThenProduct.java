package com.mycompany.mygreeter.backend.testkit.dsl.port.then.steps;

import com.mycompany.mygreeter.backend.testkit.dsl.port.then.steps.base.ThenStep;

public interface ThenProduct extends ThenStep<ThenProduct> {
    ThenProduct hasSku(String expectedSku);

    ThenProduct hasPrice(String expectedPrice);
}
