import { test, forChannels, ChannelType } from './base/fixtures.js';
import { OrderStatus } from '../../../src/testkit/common/domain/OrderStatus.js';
import { criteria } from '../../commons/criteria.js';

forChannels(ChannelType.API)(() => {
    test('shouldNotDeliverNonExistentOrder', criteria('UC-012.5'), async ({ scenario }) => {
        await scenario
            .given()
            .when()
            .deliverOrder()
            .withOrderNumber('NON-EXISTENT-ORDER-99999')
            .then()
            .shouldFail()
            .errorMessage('Order NON-EXISTENT-ORDER-99999 does not exist.');
    });

    test.each([{ status: OrderStatus.CANCELLED }, { status: OrderStatus.DELIVERED }])(
        'shouldNotDeliverOrderThatIsNotPlaced_$status',
        criteria('UC-012.6'),
        async ({ scenario, status }) => {
            await scenario
                .given()
                .order()
                .withStatus(status)
                .when()
                .deliverOrder()
                .then()
                .shouldFail()
                .errorMessage('Order cannot be delivered in its current status')
                .and()
                .order()
                .hasStatus(status);
        },
    );
});

forChannels(ChannelType.UI)(() => {
    test('shouldOfferNeitherDeliverNorCancelOnceTheOrderIsDelivered', criteria('UC-012.2'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .withStatus(OrderStatus.DELIVERED)
            .when()
            .viewOrder()
            .then()
            .shouldSucceed()
            .and()
            .order()
            .doesNotOfferDeliverOrder()
            .doesNotOfferCancelOrder();
    });

    test('customerShouldNotBeOfferedDeliverOrder', criteria('UC-012.3'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .viewOrder()
            .then()
            .shouldSucceed()
            .and()
            .order()
            .doesNotOfferDeliverOrder();
    });
});
