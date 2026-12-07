package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import com.mycompany.mygreeter.systemtest.legacy.mod04.base.BaseClientTest;

import org.junit.jupiter.api.BeforeEach;

public abstract class BaseE2eTest extends BaseClientTest {
    @BeforeEach
    void setUp() {
        setMyGreeterClient();
        setUpExternalClients();
    }

    protected abstract void setMyGreeterClient();

    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.REAL;
    }
}



