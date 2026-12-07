package com.mycompany.mygreeter;

import com.mycompany.mygreeter.core.services.external.JsonPlaceholderClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MyGreeterApplicationTests extends AbstractIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private JsonPlaceholderClient jsonPlaceholderClient;

	@Test
	void contextLoads() {
	}

	@Test
	void livenessAndReadinessProbesArePublicAndShowNoDetails() throws Exception {
		mockMvc.perform(get("/livez"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.components").doesNotExist());
		mockMvc.perform(get("/readyz"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.components").doesNotExist());
	}

	@Test
	void greetsTheUserByName() throws Exception {
		when(jsonPlaceholderClient.getUserName("1")).thenReturn(Optional.of("Leanne Graham"));

		mockMvc.perform(get("/api/greetings/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.message").value("Hello, Leanne Graham!"));
	}

	@Test
	void answersNotFoundForAnUnknownUser() throws Exception {
		when(jsonPlaceholderClient.getUserName("9999")).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/greetings/9999"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.detail").value("User with id 9999 does not exist"));
	}

	@Test
	void servesTheGreetingPage() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("aria-label=\"User Id\"")));
	}

}
