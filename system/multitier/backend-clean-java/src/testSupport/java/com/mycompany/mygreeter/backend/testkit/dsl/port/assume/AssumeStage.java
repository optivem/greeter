package com.mycompany.mygreeter.backend.testkit.dsl.port.assume;

import com.mycompany.mygreeter.backend.testkit.dsl.port.assume.steps.AssumeRunning;

public interface AssumeStage {
    AssumeRunning myGreeter();

    AssumeRunning erp();

    AssumeRunning tax();

    AssumeRunning clock();
}
