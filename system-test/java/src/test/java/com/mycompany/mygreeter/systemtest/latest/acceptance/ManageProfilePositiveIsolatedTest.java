package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import com.optivem.testing.Isolated;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

// Isolated: the two test customers are shared by every scenario, so profile changes must not run in parallel.
@Isolated
class ManageProfilePositiveIsolatedTest extends BaseAcceptanceTest {
    @Tag("UC-010.1")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldNotLetTheCustomerChangeTheEmail() {
        scenario
                .when().viewProfile()
                .then().shouldSucceed()
                    .profile()
                        .hasEmail("customer1@example.com")
                        .hasEmailThatCannotBeChanged();
    }

    @Tag("UC-010.1")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldTellTheCustomerTheProfileWasSaved() {
        scenario
                .when().updateProfile()
                .then().shouldSucceed()
                    .profile()
                        .hasMessage("Your profile has been saved.");
    }

    @Tag("UC-010.3")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldOfferOnlyTheSupportedShippingCountries() {
        scenario
                .when().viewProfile()
                .then().shouldSucceed()
                    .profile()
                        .hasCountryChoices("US", "DE", "GB");
    }

    @Tag("UC-010.4")
    @TestTemplate
    @Channel(ChannelType.UI)
    void shouldTellTheCustomerThatTaxFollowsTheShippingCountry() {
        scenario
                .when().viewProfile()
                .then().shouldSucceed()
                    .profile()
                        .hasTaxNotice("Sales tax is charged at the rate of your shipping address's country.");
    }

    // The saved address as checkout's default (the other @UC-010.5 scenario) is CheckOutPositiveIsolatedTest's
    // shouldPreselectTheSavedShippingAddress.
    // The new customer's email is unique to the run, so the email shown is checked by shouldShowSavedProfile.
}
