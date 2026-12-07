package com.mycompany.mygreeter.systemtest.latest.acceptance.base;

import com.mycompany.mygreeter.systemtest.configuration.BaseConfigurableTest;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.MyGreeterApiClient;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseApiClientTest extends BaseConfigurableTest {
    protected MyGreeterApiClient myGreeterApiClient;

    @BeforeEach
    void setUpApiClient() {
        var configuration = loadConfiguration();
        var keycloakBaseUrl = requireKeycloakBaseUrl(configuration);
        myGreeterApiClient = new MyGreeterApiClient(configuration.getMyGreeterApiBaseUrl(), keycloakBaseUrl);
    }

    @AfterEach
    void tearDownApiClient() {
        Closer.close(myGreeterApiClient);
    }

    @Override
    protected ExternalSystemMode getFixedExternalSystemMode() {
        return ExternalSystemMode.STUB;
    }
}
