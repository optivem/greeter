package com.mycompany.mygreeter.systemtest.latest.acceptance;

import com.mycompany.mygreeter.systemtest.latest.acceptance.base.BaseAcceptanceTest;
import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.optivem.testing.Channel;
import com.optivem.testing.Isolated;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestTemplate;

@Isolated("takes the shared JSONPlaceholder stub down or makes it slow; parallel runs would find it failing")
class GreetUserNegativeIsolatedTest extends BaseAcceptanceTest {
    // A down JSONPlaceholder answers at once, so only the retry backoff (well under a second) delays the 503.
    private static final int JSONPLACEHOLDER_DOWN_FAIL_FAST_SECONDS = 5;
    // A slow JSONPlaceholder costs up to 3 attempts x 2s timeout plus backoff; the stub would take 20s.
    private static final int JSONPLACEHOLDER_SLOW_FAIL_FAST_SECONDS = 12;

    @Tag("UC-001.5")
    @TestTemplate
    @Channel({ChannelType.UI, ChannelType.API})
    void shouldRejectGreetingWhenJsonPlaceholderIsUnavailable() {
        scenario
                .given().jsonPlaceholder()
                    .unavailable()
                .when().greet()
                .then().shouldFail()
                    .errorMessage("User information can't be retrieved right now");
    }

    // Resilience: the system fails fast with 503 + Retry-After instead of hanging or guessing a name.
    // API only, because the assertions are about the HTTP response.
    @Tag("UC-001.5")
    @TestTemplate
    @Channel({ChannelType.API})
    void shouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsDown() {
        scenario
                .given().jsonPlaceholder()
                    .unavailable()
                .when().greet()
                .then().shouldFail()
                    .errorMessage("User information can't be retrieved right now")
                    .serviceUnavailable()
                    .failedWithinSeconds(JSONPLACEHOLDER_DOWN_FAIL_FAST_SECONDS);
    }

    // The slow JSONPlaceholder answers only after 20s, far past the 2s outbound timeout: the call must give up on
    // its own (timeout times retries) well before JSONPlaceholder would have answered.
    @Tag("UC-001.6")
    @TestTemplate
    @Channel({ChannelType.API})
    void shouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsSlow() {
        scenario
                .given().jsonPlaceholder()
                    .slow()
                .when().greet()
                .then().shouldFail()
                    .errorMessage("User information can't be retrieved right now")
                    .serviceUnavailable()
                    .failedWithinSeconds(JSONPLACEHOLDER_SLOW_FAIL_FAST_SECONDS);
    }
}
