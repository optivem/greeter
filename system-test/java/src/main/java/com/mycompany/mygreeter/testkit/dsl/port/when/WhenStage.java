package com.mycompany.mygreeter.testkit.dsl.port.when;

// optivem-sample:begin
import com.mycompany.mygreeter.testkit.dsl.port.when.steps.WhenGreet;
// optivem-sample:end

public interface WhenStage {
    // optivem-sample:begin
    WhenGreet greet();
    // optivem-sample:end
}
