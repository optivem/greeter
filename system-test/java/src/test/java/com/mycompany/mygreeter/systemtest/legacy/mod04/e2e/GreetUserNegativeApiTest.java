package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

class GreetUserNegativeApiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterApiClient();
    }

    @Test
    void shouldRejectUserIdThatIsNotANumber() {
        var result = myGreeterApiClient.greetings().greet("abc");

        assertThatResult(result).isFailure();
        var error = result.getError();
        assertThat(error.getDetail()).isEqualTo("The request contains one or more validation errors");
        assertThat(error.getErrors()).anySatisfy(field -> {
            assertThat(field.getField()).isEqualTo("userId");
            assertThat(field.getMessage()).isEqualTo("User id must be a positive integer");
        });
    }
}
