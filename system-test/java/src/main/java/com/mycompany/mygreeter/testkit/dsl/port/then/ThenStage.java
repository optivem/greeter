package com.mycompany.mygreeter.testkit.dsl.port.then;

import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenJsonPlaceholder;
import com.mycompany.mygreeter.testkit.dsl.port.then.steps.ThenUser;

public interface ThenStage {
    ThenJsonPlaceholder jsonPlaceholder();

    ThenUser user(String userId);
}
