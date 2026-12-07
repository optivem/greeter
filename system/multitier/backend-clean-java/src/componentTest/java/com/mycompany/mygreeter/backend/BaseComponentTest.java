package com.mycompany.mygreeter.backend;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.mycompany.mygreeter.backend.backendtest.configuration.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

// Boots the whole application in-process on a random port, against a real Postgres (Testcontainers)
// and a WireMock stand-in for JSONPlaceholder.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public abstract class BaseComponentTest {

    protected static final WireMockServer JSONPLACEHOLDER = new WireMockServer(options().dynamicPort());

    static {
        JSONPLACEHOLDER.start();
    }

    @DynamicPropertySource
    static void externalSystemProperties(DynamicPropertyRegistry registry) {
        registry.add("jsonplaceholder.url", JSONPLACEHOLDER::baseUrl);
    }

    @Autowired
    protected TestRestTemplate restTemplate;

    @BeforeEach
    void resetComponentState() {
        JSONPLACEHOLDER.resetAll();
    }
}
