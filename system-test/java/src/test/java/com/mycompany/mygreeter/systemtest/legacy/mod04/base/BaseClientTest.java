package com.mycompany.mygreeter.systemtest.legacy.mod04.base;

import com.mycompany.mygreeter.systemtest.configuration.BaseConfigurableTest;
import com.mycompany.mygreeter.systemtest.configuration.Configuration;
import com.mycompany.mygreeter.testkit.driver.adapter.external.erp.client.ErpRealClient;
import com.mycompany.mygreeter.testkit.driver.adapter.external.tax.client.TaxRealClient;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.MyGreeterApiClient;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.MyGreeterUiClient;
import com.mycompany.mygreeter.systemtest.infrastructure.playwright.BrowserLifecycleExtension;
import com.mycompany.mygreeter.testkit.common.Closer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseClientTest extends BaseConfigurableTest {
    protected Configuration configuration;

    protected MyGreeterUiClient myGreeterUiClient;
    protected MyGreeterApiClient myGreeterApiClient;
    protected ErpRealClient erpClient;
    protected TaxRealClient taxClient;

    @BeforeEach
    protected void setUpConfiguration() {
        configuration = loadConfiguration();
    }

    protected void setUpMyGreeterUiClient() {
        myGreeterUiClient = new MyGreeterUiClient(configuration.getMyGreeterUiBaseUrl(), BrowserLifecycleExtension.getBrowser(), configuration.getKeycloakBaseUrl());
    }

    protected void setUpMyGreeterApiClient() {
        myGreeterApiClient = new MyGreeterApiClient(configuration.getMyGreeterApiBaseUrl(), configuration.getKeycloakBaseUrl());
    }

    protected void setUpExternalClients() {
        erpClient = new ErpRealClient(configuration.getErpBaseUrl());
        taxClient = new TaxRealClient(configuration.getTaxBaseUrl());
    }

    @AfterEach
    void tearDown() {
        Closer.close(myGreeterUiClient);
        Closer.close(myGreeterApiClient);
        Closer.close(erpClient);
        Closer.close(taxClient);
    }

}
