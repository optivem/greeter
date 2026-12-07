package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserPositiveUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterUiClient();
    }

    @Test
    void shouldGreetUser() {
        var getUserResult = jsonPlaceholderClient.getUser("1");
        assertThatResult(getUserResult).isSuccess();
        var name = getUserResult.getValue().getName();

        var greetingPage = myGreeterUiClient.openGreetingPage();
        greetingPage.inputUserId("1");
        greetingPage.clickGreet();

        var result = greetingPage.getResult();

        assertThatResult(result).isSuccess();
        assertThat(result.getValue()).isEqualTo("Hello, " + name + "!");
    }
}
