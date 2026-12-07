package com.mycompany.mygreeter.backend.component.legacy.smoke.system;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.mygreeter.backend.BaseComponentTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class MyGreeterSmokeTest extends BaseComponentTest {

    @Test
    void bootsInProcessAndServesHttp() {
        var response = restTemplate.getForEntity("/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }
}
