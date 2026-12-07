package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.*;
import static org.assertj.core.api.Assertions.assertThat;

class PlaceOrderPositiveUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterBrowser();
    }

    @Test
    void shouldPlaceOrderForValidInput() throws Exception {
        var sku = SKU + "-" + UUID.randomUUID().toString().substring(0, 8);
        var createProductJson = """
                {
                    "id": "%s",
                    "title": "Test Product",
                    "description": "Test Description",
                    "category": "Test Category",
                    "brand": "Test Brand",
                    "price": "20.00"
                }
                """.formatted(sku);

        var createProductUri = URI.create(getErpBaseUrl() + "/api/products");
        var createProductRequest = HttpRequest.newBuilder()
                .uri(createProductUri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(createProductJson))
                .build();

        var createProductResponse = erpHttpClient.send(createProductRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(createProductResponse.statusCode()).isEqualTo(201);

        myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());
        loginToMyGreeterUiIfRequired();
        myGreeterUiPage.locator("a[href='/new-order']").click();

        myGreeterUiPage.locator("[aria-label=\"SKU\"]").fill(sku);
        myGreeterUiPage.locator("[aria-label=\"Quantity\"]").fill("5");
        myGreeterUiPage.locator("[aria-label=\"Country\"]").fill(COUNTRY);
        myGreeterUiPage.locator("[aria-label=\"Place Order\"]").click();

        var successMessageText = myGreeterUiPage.locator("[role='alert'][data-notification-id]").textContent();
        var pattern = Pattern.compile("Success! Order has been created with Order Number ([\\w-]+)");
        var matcher = pattern.matcher(successMessageText);
        assertThat(matcher.find()).isTrue();
        var orderNumber = matcher.group(1);
        assertThat(orderNumber).startsWith("ORD-");

        myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());
        myGreeterUiPage.locator("a[href='/order-history']").click();
        myGreeterUiPage.locator("[aria-label='Order Number']").fill(orderNumber);
        myGreeterUiPage.locator("[aria-label='Refresh Order List']").click();

        var rowSelector = String.format("//tr[contains(., '%s')]", orderNumber);
        myGreeterUiPage.locator(rowSelector).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        assertThat(myGreeterUiPage.locator(rowSelector).isVisible()).isTrue();

        var viewDetailsSelector = String.format("%s//a[contains(text(), 'View Details')]", rowSelector);
        myGreeterUiPage.locator(viewDetailsSelector).click();

        myGreeterUiPage.locator("[aria-label='Display Order Number']")
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        assertThat(myGreeterUiPage.locator("[aria-label='Display Order Number']").textContent()).isEqualTo(orderNumber);
        assertThat(myGreeterUiPage.locator("[aria-label='Display SKU']").textContent()).isEqualTo(sku);
        assertThat(Integer.parseInt(myGreeterUiPage.locator("[aria-label='Display Quantity']").textContent())).isEqualTo(5);

        var unitPriceText = myGreeterUiPage.locator("[aria-label='Display Unit Price']").textContent().replace("$", "");
        assertThat(Double.parseDouble(unitPriceText)).isEqualTo(20.00);

        var basePriceText = myGreeterUiPage.locator("[aria-label='Display Base Price']").textContent().replace("$", "");
        assertThat(Double.parseDouble(basePriceText)).isEqualTo(100.00);

        var totalPriceText = myGreeterUiPage.locator("[aria-label='Display Total Price']").textContent().replace("$", "");
        assertThat(Double.parseDouble(totalPriceText)).isGreaterThan(0.0);

        assertThat(myGreeterUiPage.locator("[aria-label='Display Status']").textContent()).isEqualTo("PLACED");
    }
}
