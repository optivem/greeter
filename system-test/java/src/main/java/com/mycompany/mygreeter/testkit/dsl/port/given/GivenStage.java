package com.mycompany.mygreeter.testkit.dsl.port.given;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenJsonPlaceholder;
import com.mycompany.mygreeter.testkit.dsl.port.given.steps.GivenUser;
import com.mycompany.mygreeter.testkit.dsl.port.then.ThenStage;
import com.mycompany.mygreeter.testkit.dsl.port.when.WhenStage;

public interface GivenStage {
    GivenUser user();

    GivenJsonPlaceholder jsonPlaceholder();

    WhenStage when();

    ThenStage then();
}
