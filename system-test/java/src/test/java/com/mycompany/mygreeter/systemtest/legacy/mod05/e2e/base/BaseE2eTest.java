package com.mycompany.mygreeter.systemtest.legacy.mod05.e2e.base;

import com.mycompany.mygreeter.systemtest.legacy.mod05.base.BaseDriverTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseE2eTest extends BaseDriverTest {
    @BeforeEach
    void setUpDrivers() {
        setMyGreeterDriver();
        setUpExternalDrivers();
    }

    protected abstract void setMyGreeterDriver();

    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}