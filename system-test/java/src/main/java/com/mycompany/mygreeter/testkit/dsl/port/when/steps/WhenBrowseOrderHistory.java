package com.mycompany.mygreeter.testkit.dsl.port.when.steps;

import com.mycompany.mygreeter.testkit.dsl.port.when.steps.base.WhenStep;

public interface WhenBrowseOrderHistory extends WhenStep {
    WhenBrowseOrderHistory withOrderNumber(String orderNumber);

    /**
     * Filters by part of the order number of the order known by this alias, in lower case: a few characters from its
     * middle, so it matches that order only, whatever the case.
     */
    WhenBrowseOrderHistory withOrderNumberPartOf(String orderNumber);

    /** No order-number filter: every order the user may see (the default filters by the default order). */
    WhenBrowseOrderHistory withNoOrderNumberFilter();

    /** After browsing, clears the order number so all orders are listed again (UI only). */
    WhenBrowseOrderHistory withFiltersResetAfterwards();

    WhenBrowseOrderHistory withPage(String page);

    WhenBrowseOrderHistory withSize(String size);
}
