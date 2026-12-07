package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.*;
import static org.assertj.core.api.Assertions.assertThat;

class PlaceOrderNegativeUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterBrowser();
    }

    @Test
    void shouldRejectOrderWithNonIntegerQuantity() {
        myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());
        loginToMyGreeterUiIfRequired();
        myGreeterUiPage.locator("a[href='/new-order']").click();

        myGreeterUiPage.locator("[aria-label=\"SKU\"]").fill(SKU + "-" + UUID.randomUUID().toString().substring(0, 8));
        myGreeterUiPage.locator("[aria-label=\"Quantity\"]").fill("invalid-quantity");
        myGreeterUiPage.locator("[aria-label=\"Place Order\"]").click();

        var errorAlert = myGreeterUiPage.locator("[role='alert'][data-notification-id]");
        errorAlert.waitFor();
        assertThat(errorAlert.isVisible()).isTrue();
        var errorText = errorAlert.textContent();
        assertThat(errorText)
                .contains("The request contains one or more validation errors")
                .contains("quantity")
                .contains("Quantity must be an integer");
    }
}
