package com.mycompany.mygreeter.systemtest.legacy.mod05.e2e;

import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.systemtest.legacy.mod05.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;

abstract class GreetUserNegativeBaseTest extends BaseE2eTest {
    @Test
    void shouldRejectUserIdThatIsNotANumber() {
        var result = myGreeterDriver.greet(GreetRequest.builder().userId("abc").build());

        assertThatResult(result).isFailure();
        var error = result.getError();
        assertThat(error.getMessage()).isEqualTo("The request contains one or more validation errors");
        assertThat(error.getFields()).anySatisfy(field -> {
            assertThat(field.getField()).isEqualTo("userId");
            assertThat(field.getMessage()).isEqualTo("User id must be a positive integer");
        });
    }
}
