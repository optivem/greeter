package com.mycompany.mygreeter.testkit.dsl.core.usecase;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.GoToMyGreeter;
// optivem-sample:begin
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.Greet;
// optivem-sample:end

import java.io.Closeable;

public class MyGreeterDsl implements Closeable {
    private final MyGreeterDriver driver;
    private final UseCaseContext context;

    public MyGreeterDsl(MyGreeterDriver driver, UseCaseContext context) {
        this.driver = driver;
        this.context = context;
    }

    @Override
    public void close() {
        Closer.close(driver);
    }

    public GoToMyGreeter goToMyGreeter() {
        return new GoToMyGreeter(driver, context);
    }

    // optivem-sample:begin
    public Greet greet() {
        return new Greet(driver, context);
    }
    // optivem-sample:end
}
