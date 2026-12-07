package com.mycompany.mygreeter.backend.integration;

import com.mycompany.mygreeter.backend.AbstractIntegrationTest;
import com.mycompany.mygreeter.backend.core.entities.Greeting;
import com.mycompany.mygreeter.backend.core.repositories.GreetingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class GreetingRepositoryIntegrationTest extends AbstractIntegrationTest {

	@Autowired
	private GreetingRepository greetingRepository;

	@Test
	void savesAndReadsBackGreeting() {
		var greetedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);

		var saved = greetingRepository.save(new Greeting(1, "Leanne Graham", greetedAt));

		var found = greetingRepository.findById(saved.getId()).orElseThrow();
		assertThat(found.getUserId()).isEqualTo(1);
		assertThat(found.getUserName()).isEqualTo("Leanne Graham");
		assertThat(found.getGreetedAt()).isEqualTo(greetedAt);
	}
}
