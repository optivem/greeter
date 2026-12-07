package com.mycompany.mygreeter.systemtest.legacy.mod06.e2e;

import com.mycompany.mygreeter.testkit.driver.port.external.erp.dtos.ReturnsProductRequest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PlaceOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderRequest;
import com.mycompany.mygreeter.systemtest.legacy.mod06.e2e.base.BaseE2eTest;
import com.optivem.testing.Channel;

import org.junit.jupiter.api.TestTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.COUNTRY;
import static com.mycompany.mygreeter.systemtest.commons.constants.Defaults.SKU;
import static org.assertj.core.api.Assertions.assertThat;

class PlaceOrderPositiveTest extends BaseE2eTest {
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldPlaceOrderForValidInput() {
        // GivenStage
        var sku = SKU + "-" + UUID.randomUUID().toString().substring(0, 8);
        var returnsProductRequest = ReturnsProductRequest.builder()
                .sku(sku)
                .price("20.00")
                .build();

        var returnsProductResult = erpDriver.returnsProduct(returnsProductRequest);
        assertThatResult(returnsProductResult).isSuccess();

        // WhenStage
        var placeOrderRequest = PlaceOrderRequest.builder()
                .sku(sku)
                .quantity("5")
                .country(COUNTRY)
                .build();

        var placeOrderResult = myGreeterDriver.placeOrder(placeOrderRequest);
        assertThatResult(placeOrderResult).isSuccess();

        var orderNumber = placeOrderResult.getValue().getOrderNumber();
        assertThat(orderNumber).startsWith("ORD-");

        // ThenStage
        var viewOrderResult = myGreeterDriver.viewOrder(ViewOrderRequest.builder().orderNumber(orderNumber).build());
        assertThatResult(viewOrderResult).isSuccess();

        var order = viewOrderResult.getValue();
        assertThat(order.getOrderNumber()).isEqualTo(orderNumber);
        assertThat(order.getSku()).isEqualTo(sku);
        assertThat(order.getQuantity()).isEqualTo(5);
        assertThat(order.getUnitPrice()).isEqualTo(new BigDecimal("20.00"));
        assertThat(order.getTotalPrice()).isGreaterThan(BigDecimal.ZERO);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PLACED);
    }
}
