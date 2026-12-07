package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;
import com.optivem.testing.Channel;
import com.optivem.testing.DataSource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;


class DeliverOrderNegativeTest extends BaseAcceptanceTest {
    @Tag("UC-012.5")
    @TestTemplate
    @Channel({ChannelType.API})
    void shouldNotDeliverNonExistentOrder() {
        scenario
                .when().deliverOrder()
                    .withOrderNumber("NON-EXISTENT-ORDER-99999")
                .then().shouldFail()
                    .errorMessage("Order NON-EXISTENT-ORDER-99999 does not exist.");
    }

}
