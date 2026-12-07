package com.mycompany.mygreeter.systemtest.latest.base;

import com.mycompany.mygreeter.systemtest.configuration.BaseConfigurableTest;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.port.ScenarioDsl;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.systemtest.infrastructure.playwright.BrowserLifecycleExtension;
import com.optivem.testing.extensions.ChannelExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

// abstract base extended by concrete tests in sibling packages — public required
@SuppressWarnings("java:S5786")
@ExtendWith({ChannelExtension.class, BrowserLifecycleExtension.class})
public abstract class BaseScenarioDslTest extends BaseConfigurableTest {
    private UseCaseDsl app;
    protected ScenarioDsl scenario;

    @BeforeEach
    void setUp() {
        var configuration = loadConfiguration();
        app = createUseCaseDsl(configuration);
        scenario = new ScenarioDslImpl(app);
    }

    @AfterEach
    void tearDown() {
        Closer.close(app);
    }
}

