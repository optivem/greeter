package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GreetUserNegativeUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterBrowser();
    }

    @Test
    void shouldRejectUserIdThatIsNotANumber() {
        myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());
        myGreeterUiPage.locator("[aria-label=\"User Id\"]").fill("abc");
        myGreeterUiPage.locator("[aria-label=\"Greet\"]").click();

        var notification = myGreeterUiPage.locator("[role='alert'].notification.error[data-notification-id]");
        notification.waitFor();
        assertThat(notification.locator(".error-message").textContent())
                .isEqualTo("The request contains one or more validation errors");
        assertThat(notification.locator(".field-error").allTextContents())
                .contains("userId: User id must be a positive integer");
    }
}
