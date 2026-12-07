package com.mycompany.mygreeter.backend.usecases.commands.greeting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mycompany.mygreeter.backend.domain.entities.Greeting;
import com.mycompany.mygreeter.backend.domain.exceptions.ValidationException;
import com.mycompany.mygreeter.backend.domain.gateways.UserDirectory;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import com.mycompany.mygreeter.backend.usecases.UseCaseError;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class GreetUserTest {

    private final List<Greeting> saved = new ArrayList<>();
    private final UserDirectory directory = userId ->
        userId.value() == 1 ? Optional.of(new UserName("Leanne Graham")) : Optional.empty();
    private final GreetUser greetUser = new GreetUser(directory, saved::add);

    @Test
    void greetsTheUserByNameAndRecordsTheGreeting() {
        var result = greetUser.execute(new GreetUserRequest("1"));

        assertThat(result.isOk()).isTrue();
        assertThat(result.value().message()).isEqualTo("Hello, Leanne Graham!");
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).userId().value()).isEqualTo(1);
    }

    @Test
    void reportsAnUnknownUserAndRecordsNothing() {
        var result = greetUser.execute(new GreetUserRequest("5"));

        assertThat(result.error()).isEqualTo(new UseCaseError.NotFound("User with id", "5"));
        assertThat(saved).isEmpty();
    }

    @Test
    void refusesAUserIdThatIsNotAPositiveInteger() {
        assertThatThrownBy(() -> greetUser.execute(new GreetUserRequest("abc")))
            .isInstanceOf(ValidationException.class);
        assertThat(saved).isEmpty();
    }
}
