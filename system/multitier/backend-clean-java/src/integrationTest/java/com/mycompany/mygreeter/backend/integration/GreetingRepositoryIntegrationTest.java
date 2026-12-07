package com.mycompany.mygreeter.backend.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.mygreeter.backend.backendtest.configuration.TestcontainersConfiguration;
import com.mycompany.mygreeter.backend.domain.entities.Greeting;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import com.mycompany.mygreeter.backend.infrastructure.persistence.adapters.GreetingRepositoryAdapter;
import com.mycompany.mygreeter.backend.infrastructure.persistence.repositories.GreetingJpaRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class GreetingRepositoryIntegrationTest {

    @Autowired
    private GreetingRepositoryAdapter adapter;

    @Autowired
    private GreetingJpaRepository jpaRepository;

    @Test
    void savesAndReadsBackGreeting() {
        var greetedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);

        adapter.save(new Greeting(new UserId(1), new UserName("Leanne Graham"), greetedAt));

        assertThat(jpaRepository.findAll()).anySatisfy(row -> {
            assertThat(row.getUserId()).isEqualTo(1);
            assertThat(row.getUserName()).isEqualTo("Leanne Graham");
            assertThat(row.getGreetedAt()).isEqualTo(greetedAt);
        });
    }
}
