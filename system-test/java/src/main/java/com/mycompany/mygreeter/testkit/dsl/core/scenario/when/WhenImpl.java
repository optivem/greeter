package com.mycompany.mygreeter.testkit.dsl.core.scenario.when;

import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.DefaultGivens;
// optivem-sample:begin
import com.mycompany.mygreeter.testkit.dsl.core.scenario.when.steps.WhenGreetImpl;
// optivem-sample:end
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.when.WhenStage;

public class WhenImpl implements WhenStage {
    private final UseCaseDsl app;
    private final ScenarioDslImpl scenario;
    private final DefaultGivens defaults;

    public WhenImpl(UseCaseDsl app, ScenarioDslImpl scenario, DefaultGivens defaults) {
        this.app = app;
        this.scenario = scenario;
        this.defaults = defaults;
    }

    public WhenImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        this(app, scenario, new DefaultGivens(app));
    }

    private void ensureDefaults() {
        defaults.ensure(true);
    }

    // optivem-sample:begin
    @Override
    public WhenGreetImpl greet() {
        ensureDefaults();
        return new WhenGreetImpl(app, scenario);
    }
    // optivem-sample:end
}
