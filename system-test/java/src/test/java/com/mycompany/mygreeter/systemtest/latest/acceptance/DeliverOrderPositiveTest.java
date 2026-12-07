package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;
import com.optivem.testing.Channel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

class DeliverOrderPositiveTest extends BaseAcceptanceTest {
    @Tag("UC-012.1")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldHaveDeliveredStatusWhenDelivered() {
        scenario
                .given().order()
                    .placedByCustomer()
                .and().loggedInAsAdmin()
                .when().deliverOrder()
                .then().shouldSucceed()
                .and().order()
                    .hasStatus(OrderStatus.DELIVERED);
    }

    @Tag("UC-012.3")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void adminShouldBeAbleToDeliverAnotherCustomersOrder() {
        scenario
                .given().order()
                    .placedByCustomer("B")
                .and().loggedInAsAdmin()
                .when().deliverOrder()
                .then().shouldSucceed()
                .and().order()
                    .hasStatus(OrderStatus.DELIVERED);
    }

    @Tag("UC-012.2")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldOfferToDeliverAPlacedOrder() {
        scenario
                .given().order()
                    .placedByCustomer()
                .and().loggedInAsAdmin()
                .when().viewOrder()
                .then().shouldSucceed()
                .and().order()
                    .offersDeliverOrder();
    }
}
