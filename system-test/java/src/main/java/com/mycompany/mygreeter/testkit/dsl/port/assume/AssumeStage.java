package com.mycompany.mygreeter.testkit.dsl.port.assume;

import com.mycompany.mygreeter.testkit.dsl.port.assume.steps.AssumeRunning;

public interface AssumeStage {
    AssumeRunning myGreeter();

    AssumeRunning erp();

    AssumeRunning tax();

    AssumeRunning clock();

    AssumeRunning identityProvider();
}
