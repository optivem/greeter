package com.mycompany.mygreeter.systemtest.latest.dsl;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserRequest;
import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Runs without Docker: the DSL is wired to mocked drivers.
class DefaultGivensTest {
    private final JsonPlaceholderDriver jsonPlaceholder = mock(JsonPlaceholderDriver.class);
    private final MyGreeterDriver myGreeter = mock(MyGreeterDriver.class);

    private ScenarioDslImpl scenario() {
        when(jsonPlaceholder.returnsUser(any())).thenReturn(Result.success());
        when(myGreeter.greet(any())).thenReturn(Result.success(new GreetResponse("Hello, Test!")));

        var app = new UseCaseDsl(ExternalSystemMode.STUB, ChannelMode.STATIC, channel -> myGreeter, () -> jsonPlaceholder);
        return new ScenarioDslImpl(app);
    }

    @Test
    void greetWithoutDeclaredUserShouldCreateDefaultUserExactlyOnce() {
        scenario()
                .when().greet()
                .then().shouldSucceed();

        var request = ArgumentCaptor.forClass(ReturnsUserRequest.class);
        verify(jsonPlaceholder, times(1)).returnsUser(request.capture());
        assertThat(request.getValue().getUserId()).isEqualTo("1");
        assertThat(request.getValue().getName()).isEqualTo("Leanne Graham");
    }

    @Test
    void declaredUserShouldReplaceTheDefaultUser() {
        scenario()
                .given().user().withId("2").withName("Ervin Howell")
                .when().greet().withUserId("2")
                .then().shouldSucceed();

        var request = ArgumentCaptor.forClass(ReturnsUserRequest.class);
        verify(jsonPlaceholder, times(1)).returnsUser(request.capture());
        assertThat(request.getValue().getUserId()).isEqualTo("2");
        assertThat(request.getValue().getName()).isEqualTo("Ervin Howell");
    }
}
