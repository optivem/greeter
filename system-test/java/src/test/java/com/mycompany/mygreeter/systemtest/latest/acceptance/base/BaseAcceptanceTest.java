package com.mycompany.mygreeter.systemtest.latest.acceptance.base;

import com.mycompany.mygreeter.systemtest.configuration.Configuration;
import com.mycompany.mygreeter.systemtest.latest.base.BaseScenarioDslTest;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;

public abstract class BaseAcceptanceTest extends BaseScenarioDslTest {
    @Override
    protected Configuration loadConfiguration() {
        var configuration = super.loadConfiguration();
        requireKeycloakBaseUrl(configuration);
        return configuration;
    }

    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }
}
