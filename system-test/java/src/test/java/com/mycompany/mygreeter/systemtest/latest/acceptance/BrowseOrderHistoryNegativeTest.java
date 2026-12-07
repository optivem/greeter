package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_ORDER_NUMBER;

class BrowseOrderHistoryNegativeTest extends BaseAcceptanceTest {
    @Tag("UC-002.8")
    @TestTemplate
    @Channel(ChannelType.API)
    void shouldRejectPageSizeAboveTheCap() {
        scenario
                .when().browseOrderHistory()
                    .withSize("101")
                .then().shouldFail()
                    .errorMessage("The request contains one or more validation errors")
                    .fieldErrorMessage("size", "Page size must be between 1 and 100");
    }

    @Tag("UC-002.8")
    @TestTemplate
    @Channel(ChannelType.API)
    void shouldRejectPageBelowTheFirst() {
        scenario
                .when().browseOrderHistory()
                    .withPage("0")
                .then().shouldFail()
                    .errorMessage("The request contains one or more validation errors")
                    .fieldErrorMessage("page", "Page must be 1 or greater");
    }

    @Tag("UC-002.8")
    @TestTemplate
    @Channel(ChannelType.API)
    void shouldRejectPageSizeBelowOne() {
        scenario
                .when().browseOrderHistory()
                    .withSize("0")
                .then().shouldFail()
                    .errorMessage("The request contains one or more validation errors")
                    .fieldErrorMessage("size", "Page size must be between 1 and 100");
    }

    @Tag("UC-002.9")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldShowNoOrdersWhenNoOrderMatchesTheFilter() {
        scenario
                .when().browseOrderHistory()
                    .withOrderNumber("NON-EXISTENT-ORDER-99999")
                .then().shouldSucceed()
                    .orderHistory()
                        .isEmpty();
    }

    // API only: a customer's order history has no customer filter to choose another customer with.
    // Not covered: the @UC-011.5 order with no recorded customer (such an order cannot be placed).
    @Tag("UC-002.9")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldTellTheCustomerWhenNoOrderMatchesTheFilter() {
        scenario
                .when().browseOrderHistory()
                    .withOrderNumber("NON-EXISTENT-ORDER-99999")
                .then().shouldSucceed()
                    .orderHistory()
                        .isEmpty()
                        .showsMessage("No orders found");
    }
}
