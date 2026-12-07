package com.mycompany.mygreeter.backend.contract;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import com.mycompany.mygreeter.backend.AbstractIntegrationTest;
import com.mycompany.mygreeter.backend.core.services.external.JsonPlaceholderClient;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.when;

/**
 * Replays the frontend consumer contract against the in-process provider, with JSONPlaceholder
 * replaced by a test double and the database on the Testcontainers Postgres. Fails the build if the
 * backend drifts from the contract.
 *
 * <p>The contract is read from the repo-owned {@code contracts/} folder (the consumer writes the
 * pact there; this provider reads it from the same neutral location).
 */
@Provider("backend")
@PactFolder("../../../contracts")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BackendPactVerificationTest extends AbstractIntegrationTest {

	@LocalServerPort
	private int port;

	@MockitoBean
	private JsonPlaceholderClient jsonPlaceholderClient;

	@BeforeEach
	void setTarget(PactVerificationContext context) {
		context.setTarget(new HttpTestTarget("localhost", port));
	}

	@TestTemplate
	@ExtendWith(PactVerificationInvocationContextProvider.class)
	void verify(PactVerificationContext context) {
		context.verifyInteraction();
	}

	@State("user 1 exists")
	void userOneExists() {
		when(jsonPlaceholderClient.getUserName("1")).thenReturn(Optional.of("Leanne Graham"));
	}
}
