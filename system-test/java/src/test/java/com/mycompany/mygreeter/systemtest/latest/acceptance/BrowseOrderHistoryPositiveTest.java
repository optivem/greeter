package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_ORDER_NUMBER;
import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_SKU;

class BrowseOrderHistoryPositiveTest extends BaseAcceptanceTest {
    // Not covered: the "newest first" order of @UC-011.1 (the given orders cannot be dated) and @UC-011.2 (an order
    // with no recorded customer cannot be placed).
    // Opening the linked order is ViewOrderPositiveTest's adminShouldBeAbleToViewAnotherCustomersOrder.
    @Tag("UC-002.3")
    @TestTemplate
    @Channel(ChannelType.API)
    void shouldShowTheFirstPageOf50OrdersByDefault() {
        scenario
                .when().browseOrderHistory()
                    .withNoOrderNumberFilter()
                .then().shouldSucceed()
                    .orderHistory()
                        .hasPage(1)
                        .hasPageSize(50);
    }

    // Opening the linked order is ViewOrderPositiveTest's customerShouldBeAbleToViewOwnOrder.
}
