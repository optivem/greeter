package com.mycompany.mygreeter.systemtest.legacy.mod11.contract.jsonplaceholder;

import com.mycompany.mygreeter.systemtest.legacy.mod11.contract.base.BaseExternalSystemContractTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public abstract class JsonPlaceholderBaseContractTest extends BaseExternalSystemContractTest {
    @Test
    void shouldBeAbleToGetUser() {
        assertDoesNotThrow(() -> scenario
                .given().user().withId("1").withName("Leanne Graham")
                .then().user("1").hasUserId("1").hasName("Leanne Graham"));
    }
}
