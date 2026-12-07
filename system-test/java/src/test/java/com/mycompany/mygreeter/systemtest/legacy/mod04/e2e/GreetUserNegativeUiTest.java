package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserNegativeUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterUiClient();
    }

    @Test
    void shouldRejectUserIdThatIsNotANumber() {
        var greetingPage = myGreeterUiClient.openGreetingPage();
        greetingPage.inputUserId("abc");
        greetingPage.clickGreet();

        var result = greetingPage.getResult();

        assertThatResult(result).isFailure();
        var error = result.getError();
        assertThat(error.getMessage()).isEqualTo("The request contains one or more validation errors");
        assertThat(error.getFields()).anySatisfy(field -> {
            assertThat(field.getField()).isEqualTo("userId");
            assertThat(field.getMessage()).isEqualTo("User id must be a positive integer");
        });
    }
}
