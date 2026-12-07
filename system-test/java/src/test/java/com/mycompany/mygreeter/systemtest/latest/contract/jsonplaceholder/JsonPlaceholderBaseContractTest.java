package com.mycompany.mygreeter.systemtest.latest.contract.jsonplaceholder;

import com.mycompany.mygreeter.systemtest.latest.contract.base.BaseExternalSystemContractTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public abstract class JsonPlaceholderBaseContractTest extends BaseExternalSystemContractTest {
    @Test
    void shouldBeAbleToGetUser() {
        assertDoesNotThrow(() -> scenario
                .given().user().withId("1").withName("Leanne Graham")
                .then().user("1").hasUserId("1").hasName("Leanne Graham"));
    }

    @Test
    void shouldBeAbleToGetAnotherUser() {
        assertDoesNotThrow(() -> scenario
                .given().user().withId("2").withName("Ervin Howell")
                .then().user("2").hasUserId("2").hasName("Ervin Howell"));
    }

    @Test
    void shouldReportUnknownUser() {
        assertDoesNotThrow(() -> scenario
                .given().user().withId("9999").thatDoesNotExist()
                .then().jsonPlaceholder().hasNoUser("9999"));
    }
}
