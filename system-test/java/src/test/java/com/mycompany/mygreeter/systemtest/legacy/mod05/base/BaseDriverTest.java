package com.mycompany.mygreeter.systemtest.legacy.mod05.base;

import com.mycompany.mygreeter.systemtest.configuration.BaseConfigurableTest;
import com.mycompany.mygreeter.systemtest.configuration.Configuration;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.JsonPlaceholderRealDriver;
import com.mycompany.mygreeter.testkit.driver.adapter.api.MyGreeterApiDriver;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.MyGreeterUiDriver;
import com.mycompany.mygreeter.systemtest.infrastructure.playwright.BrowserLifecycleExtension;
import com.mycompany.mygreeter.testkit.common.Closer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseDriverTest extends BaseConfigurableTest {
    protected Configuration configuration;

    protected MyGreeterDriver myGreeterDriver;
    protected JsonPlaceholderRealDriver jsonPlaceholderDriver;

    @BeforeEach
    protected void setUpConfiguration() {
        configuration = loadConfiguration();
    }

    protected void setUpMyGreeterUiDriver() {
        myGreeterDriver = new MyGreeterUiDriver(configuration.getMyGreeterUiBaseUrl(), BrowserLifecycleExtension.getBrowser());
    }

    protected void setUpMyGreeterApiDriver() {
        myGreeterDriver = new MyGreeterApiDriver(configuration.getMyGreeterApiBaseUrl());
    }

    protected void setUpExternalDrivers() {
        jsonPlaceholderDriver = new JsonPlaceholderRealDriver(configuration.getJsonPlaceholderBaseUrl());
    }

    @AfterEach
    void tearDown() {
        Closer.close(myGreeterDriver);
        Closer.close(jsonPlaceholderDriver);
    }
}
