package com.mycompany.mygreeter.systemtest.legacy.mod05.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod05.base.BaseDriverTest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;

public abstract class MyGreeterBaseSmokeTest extends BaseDriverTest {
    @BeforeEach
    void setUp() {
        setMyGreeterDriver();
    }

    protected abstract void setMyGreeterDriver();

    @Test
    void shouldBeAbleToGoToMyGreeter() {
        var result = myGreeterDriver.goToMyGreeter(GoToMyGreeterRequest.builder().build());
        assertThatResult(result).isSuccess();
    }
}

