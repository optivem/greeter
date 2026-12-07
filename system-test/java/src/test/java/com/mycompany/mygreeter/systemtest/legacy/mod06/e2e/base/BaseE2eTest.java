package com.mycompany.mygreeter.systemtest.legacy.mod06.e2e.base;

import com.mycompany.mygreeter.systemtest.legacy.mod06.base.BaseChannelDriverTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public abstract class BaseE2eTest extends BaseChannelDriverTest {
    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}



