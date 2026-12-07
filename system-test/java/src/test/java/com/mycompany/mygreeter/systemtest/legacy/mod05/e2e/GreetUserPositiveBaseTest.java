package com.mycompany.mygreeter.systemtest.legacy.mod05.e2e;

import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserRequest;
import com.mycompany.mygreeter.systemtest.legacy.mod05.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

abstract class GreetUserPositiveBaseTest extends BaseE2eTest {
    @Test
    void shouldGreetUser() {
        // GivenStage
        var getUserResult = jsonPlaceholderDriver.getUser(GetUserRequest.builder().userId("1").build());
        assertThatResult(getUserResult).isSuccess();
        var name = getUserResult.getValue().getName();

        // WhenStage
        var greetResult = myGreeterDriver.greet(GreetRequest.builder().userId("1").build());

        // ThenStage
        assertThatResult(greetResult).isSuccess();
        assertThat(greetResult.getValue().getMessage()).isEqualTo("Hello, " + name + "!");
    }
}
