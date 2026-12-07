package com.mycompany.mygreeter.systemtest.legacy.mod04.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod04.e2e.base.BaseE2eTest;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.ApiIdentity;
import com.mycompany.mygreeter.testkit.driver.adapter.external.identity.KeycloakIdentityProviderDriver;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.TestUser;
import com.mycompany.mygreeter.testkit.driver.port.UserIdentity;
import com.mycompany.mygreeter.testkit.driver.port.dtos.PublishCouponRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.mycompany.mygreeter.testkit.common.ResultAssert.assertThatResult;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ApiAuthorizationTest extends BaseE2eTest {
    private KeycloakIdentityProviderDriver identityProvider;

    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterApiClient();
    }

    @BeforeEach
    void requireKeycloak() {
        var keycloakBaseUrl = configuration.getKeycloakBaseUrl();
        assumeTrue(keycloakBaseUrl != null && !keycloakBaseUrl.isBlank(),
                "Authorization tests require KEYCLOAK_URL to be set");
    }

    @AfterEach
    void deleteCreatedUsers() {
        if (identityProvider != null) {
            identityProvider.close();
        }
    }

    @Test
    void shouldNotRequireTokenForHealth() {
        var result = myGreeterApiClient.as(ApiIdentity.ANONYMOUS).health().checkHealth();

        assertThatResult(result).isSuccess();
    }

    @Test
    void shouldRejectRequestWithoutToken() {
        var result = myGreeterApiClient.as(ApiIdentity.ANONYMOUS).orders().viewOrder("ORD-NONEXISTENT");

        assertThatResult(result).isFailure();
        assertThat(result.getError().getStatus()).isEqualTo(401);
    }

    @Test
    void shouldRejectCustomerPublishingCoupon() {
        var result = myGreeterApiClient.as(ApiIdentity.CUSTOMER).coupons().publishCoupon(newCouponRequest());

        assertThatResult(result).isFailure();
        assertThat(result.getError().getStatus()).isEqualTo(403);
    }

    @Test
    void shouldAllowAdminToPublishCoupon() {
        identityProvider = new KeycloakIdentityProviderDriver(configuration.getKeycloakBaseUrl());
        var admin = UserIdentity.admin(identityProvider.createAdmin("Test", "Admin", null));

        var result = myGreeterApiClient.asUser(TestUser.of(admin)).coupons().publishCoupon(newCouponRequest());

        assertThatResult(result).isSuccess();
    }

    private static PublishCouponRequest newCouponRequest() {
        return PublishCouponRequest.builder()
                .code("AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .discountRate("0.10")
                .build();
    }
}
