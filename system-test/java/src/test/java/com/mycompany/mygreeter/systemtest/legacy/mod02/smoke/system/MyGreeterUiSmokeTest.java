package com.mycompany.mygreeter.systemtest.legacy.mod02.smoke.system;

import com.mycompany.mygreeter.systemtest.legacy.mod02.base.BaseRawTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MyGreeterUiSmokeTest extends BaseRawTest {
    @BeforeEach
    void setUp() {
        setUpMyGreeterBrowser();
    }

    @Test
    void shouldBeAbleToGoToMyGreeter() {
        var response = myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());

        assertThat(response.status()).isEqualTo(200);

        loginToMyGreeterUiIfRequired();

        var contentType = response.headers().get("content-type");
        assertThat(contentType).isNotNull().contains("text/html");

        var pageContent = myGreeterUiPage.content();
        assertThat(pageContent).contains("<html").contains("</html>");
    }
}


