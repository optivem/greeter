package com.mycompany.mygreeter.backend.core.services;

import com.mycompany.mygreeter.backend.core.entities.Greeting;
import com.mycompany.mygreeter.backend.core.exceptions.UnknownUserException;
import com.mycompany.mygreeter.backend.core.exceptions.ValidationException;
import com.mycompany.mygreeter.backend.core.repositories.GreetingRepository;
import com.mycompany.mygreeter.backend.core.services.external.JsonPlaceholderClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GreetingServiceTest {

    private final JsonPlaceholderClient jsonPlaceholderClient = mock(JsonPlaceholderClient.class);
    private final GreetingRepository greetingRepository = mock(GreetingRepository.class);
    private final GreetingService service = new GreetingService(jsonPlaceholderClient, greetingRepository);

    @Test
    void greetsTheUserByNameAndRecordsTheGreeting() {
        when(jsonPlaceholderClient.getUserName("1")).thenReturn(Optional.of("Leanne Graham"));

        var response = service.greet("1");

        assertThat(response.message()).isEqualTo("Hello, Leanne Graham!");
        var saved = ArgumentCaptor.forClass(Greeting.class);
        verify(greetingRepository).save(saved.capture());
        assertThat(saved.getValue().getUserId()).isEqualTo(1);
        assertThat(saved.getValue().getUserName()).isEqualTo("Leanne Graham");
    }

    @Test
    void rejectsAnUnknownUser() {
        when(jsonPlaceholderClient.getUserName("9999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.greet("9999"))
            .isInstanceOf(UnknownUserException.class)
            .hasMessage("User with id 9999 does not exist");
        verify(greetingRepository, never()).save(any());
    }

    @Test
    void rejectsAUserIdThatIsNotAPositiveInteger() {
        assertThatThrownBy(() -> service.greet("abc"))
            .isInstanceOf(ValidationException.class)
            .hasMessage("User id must be a positive integer");
        verify(jsonPlaceholderClient, never()).getUserName(any());
    }
}
