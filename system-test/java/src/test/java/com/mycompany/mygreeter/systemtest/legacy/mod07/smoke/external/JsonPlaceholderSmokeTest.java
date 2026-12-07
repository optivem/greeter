package com.mycompany.mygreeter.systemtest.legacy.mod07.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod07.base.BaseUseCaseDslTest;
import org.junit.jupiter.api.Test;

class JsonPlaceholderSmokeTest extends BaseUseCaseDslTest {
    @Test
    void shouldBeAbleToGoToJsonPlaceholder() {
        app.jsonPlaceholder().goToJsonPlaceholder()
                .execute()
                .shouldSucceed();
    }
}
