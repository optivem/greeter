package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserPositiveApiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterApiClient();
    }

    @Test
    void shouldGreetUser() {
        var getUserResult = jsonPlaceholderClient.getUser("1");
        assertThatResult(getUserResult).isSuccess();
        var name = getUserResult.getValue().getName();

        var greetResult = myGreeterApiClient.greetings().greet("1");

        assertThatResult(greetResult).isSuccess();
        assertThat(greetResult.getValue().getMessage()).isEqualTo("Hello, " + name + "!");
    }
}
