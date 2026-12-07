package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.GetUser;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.GoToJsonPlaceholder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.ReturnsSlow;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.ReturnsUnavailable;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.ReturnsUser;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases.ReturnsUserNotFound;

public class JsonPlaceholderDsl implements AutoCloseable {
    protected final JsonPlaceholderDriver driver;
    protected final UseCaseContext context;

    public JsonPlaceholderDsl(JsonPlaceholderDriver driver, UseCaseContext context) {
        this.driver = driver;
        this.context = context;
    }

    @Override
    public void close() {
        Closer.close(driver);
    }

    public GoToJsonPlaceholder goToJsonPlaceholder() {
        return new GoToJsonPlaceholder(driver, context);
    }

    public ReturnsUser returnsUser() {
        return new ReturnsUser(driver, context);
    }

    public GetUser getUser() {
        return new GetUser(driver, context);
    }

    public ReturnsUserNotFound returnsUserNotFound() {
        return new ReturnsUserNotFound(driver, context);
    }

    public ReturnsUnavailable returnsUnavailable() {
        return new ReturnsUnavailable(driver, context);
    }

    public ReturnsSlow returnsSlow() {
        return new ReturnsSlow(driver, context);
    }
}
