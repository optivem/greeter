package com.mycompany.mygreeter.systemtest.legacy.mod07.e2e.base;

import com.mycompany.mygreeter.systemtest.legacy.mod07.base.BaseUseCaseDslTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public abstract class BaseE2eTest extends BaseUseCaseDslTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}




