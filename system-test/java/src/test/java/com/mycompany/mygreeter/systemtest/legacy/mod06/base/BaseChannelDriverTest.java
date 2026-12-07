package com.mycompany.mygreeter.systemtest.legacy.mod06.base;

import com.mycompany.mygreeter.systemtest.configuration.BaseConfigurableTest;
import com.mycompany.mygreeter.systemtest.configuration.Configuration;
import com.mycompany.mygreeter.testkit.driver.adapter.external.erp.ErpRealDriver;
import com.mycompany.mygreeter.testkit.driver.adapter.external.tax.TaxRealDriver;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.driver.adapter.api.MyGreeterApiDriver;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.MyGreeterUiDriver;
import com.mycompany.mygreeter.systemtest.infrastructure.playwright.BrowserLifecycleExtension;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.optivem.testing.contexts.ChannelContext;
import com.optivem.testing.extensions.ChannelExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(ChannelExtension.class)
public abstract class BaseChannelDriverTest extends BaseConfigurableTest {
    protected MyGreeterDriver myGreeterDriver;
    protected ErpRealDriver erpDriver;
    protected TaxRealDriver taxDriver;

    @BeforeEach
    void setUp() {
        var configuration = loadConfiguration();

        myGreeterDriver = createChannelMyGreeterDriver(configuration);
        erpDriver = new ErpRealDriver(configuration.getErpBaseUrl());
        taxDriver = new TaxRealDriver(configuration.getTaxBaseUrl());
    }

    @AfterEach
    void tearDown() {
        Closer.close(myGreeterDriver);
        Closer.close(erpDriver);
        Closer.close(taxDriver);
    }

    private MyGreeterDriver createChannelMyGreeterDriver(Configuration configuration) {
        var channel = ChannelContext.get();

        if(channel == null) {
            return null;
        }

        if (ChannelType.UI.equals(channel)) {
            return new MyGreeterUiDriver(configuration.getMyGreeterUiBaseUrl(), BrowserLifecycleExtension.getBrowser(), configuration.getKeycloakBaseUrl());
        } else if (ChannelType.API.equals(channel)) {
            return new MyGreeterApiDriver(configuration.getMyGreeterApiBaseUrl(), configuration.getKeycloakBaseUrl());
        } else {
            throw new IllegalStateException("Unknown channel: " + channel);
        }
    }
}
