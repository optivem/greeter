package com.mycompany.mygreeter.systemtest.latest.e2e.base;

import com.mycompany.mygreeter.systemtest.latest.base.BaseScenarioDslTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public abstract class BaseE2eTest extends BaseScenarioDslTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}




