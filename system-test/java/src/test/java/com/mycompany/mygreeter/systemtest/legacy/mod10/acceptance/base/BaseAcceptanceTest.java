package com.mycompany.mygreeter.systemtest.legacy.mod10.acceptance.base;

import com.mycompany.mygreeter.systemtest.legacy.mod10.base.BaseScenarioDslTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public abstract class BaseAcceptanceTest extends BaseScenarioDslTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }
}



