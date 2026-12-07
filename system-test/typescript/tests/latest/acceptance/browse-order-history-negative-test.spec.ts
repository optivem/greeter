import { test, forChannels, ChannelType } from './base/fixtures.js';
import { criteria } from '../../commons/criteria.js';

forChannels(ChannelType.UI, ChannelType.API)(() => {
    test('shouldShowNoOrdersWhenNoOrderMatchesTheFilter', criteria('UC-002.9'), async ({ scenario }) => {
        await scenario
            .given()
            .when()
            .browseOrderHistory()
            .withOrderNumber('NON-EXISTENT-ORDER-99999')
            .then()
            .shouldSucceed()
            .orderHistory()
            .isEmpty();
    });

});

forChannels(ChannelType.API)(() => {
    test('shouldRejectPageSizeAboveTheCap', criteria('UC-002.8'), async ({ scenario }) => {
        await scenario
            .when()
            .browseOrderHistory()
            .withSize('101')
            .then()
            .shouldFail()
            .errorMessage('The request contains one or more validation errors')
            .fieldErrorMessage('size', 'Page size must be between 1 and 100');
    });

    test('shouldRejectPageBelowTheFirst', criteria('UC-002.8'), async ({ scenario }) => {
        await scenario
            .when()
            .browseOrderHistory()
            .withPage('0')
            .then()
            .shouldFail()
            .errorMessage('The request contains one or more validation errors')
            .fieldErrorMessage('page', 'Page must be 1 or greater');
    });
});

forChannels(ChannelType.API)(() => {
    test('shouldRejectPageSizeBelowOne', criteria('UC-002.8'), async ({ scenario }) => {
        await scenario
            .when()
            .browseOrderHistory()
            .withSize('0')
            .then()
            .shouldFail()
            .errorMessage('The request contains one or more validation errors')
            .fieldErrorMessage('size', 'Page size must be between 1 and 100');
    });
});

forChannels(ChannelType.UI)(() => {

    test('shouldTellTheCustomerWhenNoOrderMatchesTheFilter', criteria('UC-002.9'), async ({ scenario }) => {
        await scenario
            .given()
            .when()
            .browseOrderHistory()
            .withOrderNumber('NON-EXISTENT-ORDER-99999')
            .then()
            .shouldSucceed()
            .orderHistory()
            .isEmpty()
            .showsMessage('No orders found');
    });
});
