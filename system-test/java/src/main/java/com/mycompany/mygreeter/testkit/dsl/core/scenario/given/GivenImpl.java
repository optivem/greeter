package com.mycompany.mygreeter.testkit.dsl.core.scenario.given;

import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.DefaultGivens;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenJsonPlaceholderImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.given.steps.GivenUserImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.then.ThenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.when.WhenImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.given.GivenStage;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;

import java.util.ArrayList;
import java.util.List;

public class GivenImpl implements GivenStage {
    private final UseCaseDsl app;
    private final ScenarioDslImpl scenario;
    private final List<GivenUserImpl> users;
    private GivenJsonPlaceholderImpl jsonPlaceholder;
    private final DefaultGivens defaults;

    public GivenImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        this.app = app;
        this.scenario = scenario;
        this.defaults = new DefaultGivens(app);
        this.users = new ArrayList<>();
    }

    @Override
    public GivenUserImpl user() {
        defaults.markUser();
        var user = new GivenUserImpl(this);
        users.add(user);
        return user;
    }

    @Override
    public GivenJsonPlaceholderImpl jsonPlaceholder() {
        jsonPlaceholder = new GivenJsonPlaceholderImpl(this);
        return jsonPlaceholder;
    }

    public WhenImpl when() {
        setup();
        return new WhenImpl(app, scenario, defaults);
    }

    public ThenStage then() {
        setup();
        return new ThenImpl(app);
    }

    private void setup() {
        for (var user : users) {
            user.execute(app);
        }
        if (jsonPlaceholder != null) {
            jsonPlaceholder.execute(app);
        }
    }
}
