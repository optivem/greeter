import { test, forChannels, ChannelType } from './base/fixtures.js';
import { DEFAULTS } from '../../../src/testkit/dsl/core/scenario/defaults.js';
import { criteria } from '../../commons/criteria.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('customerShouldSeeOwnOrderInHistory', criteria('UC-002.1', 'UC-002.2', 'UC-011.5'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .browseOrderHistory()
            .then()
            .shouldSucceed()
            .orderHistory()
            .containsOrder(DEFAULTS.ORDER_NUMBER);
    });

    test('adminShouldSeeCustomerOrderInHistory', criteria('UC-011.1'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .browseOrderHistory()
            .then()
            .shouldSucceed()
            .orderHistory()
            .containsOrder(DEFAULTS.ORDER_NUMBER);
    });

});

forChannels(ChannelType.API)(() => {
    test('firstPageShouldReportTheTotalNumberOfMatchingOrders', criteria('UC-002.3'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .browseOrderHistory()
            .withPage('1')
            .withSize('1')
            .then()
            .shouldSucceed()
            .orderHistory()
            .containsOrder(DEFAULTS.ORDER_NUMBER)
            .hasTotalElements(1);
    });

    test('pagePastTheLastShouldBeEmpty', criteria('UC-002.3'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .browseOrderHistory()
            .withPage('2')
            .then()
            .shouldSucceed()
            .orderHistory()
            .isEmpty();
    });
});

forChannels(ChannelType.API)(() => {
    test('shouldShowTheFirstPageOf50OrdersByDefault', criteria('UC-002.3'), async ({ scenario }) => {
        await scenario
            .given()
            .when()
            .browseOrderHistory()
            .withNoOrderNumberFilter()
            .then()
            .shouldSucceed()
            .orderHistory()
            .hasPage(1)
            .hasPageSize(50);
    });
});

forChannels(ChannelType.UI)(() => {
    // Opening the linked order is view-order-positive-test's customerShouldBeAbleToViewOwnOrder.
    test('shouldLinkEachOfTheCustomersOrdersToItsDetails', criteria('UC-002.1'), async ({ scenario }) => {
        await scenario
            .given()
            .order()
            .when()
            .browseOrderHistory()
            .then()
            .shouldSucceed()
            .orderHistory()
            .linksOrderToItsDetails(DEFAULTS.ORDER_NUMBER);
    });
});
