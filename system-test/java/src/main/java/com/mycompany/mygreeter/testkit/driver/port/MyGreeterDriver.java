package com.mycompany.mygreeter.testkit.driver.port;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

public interface MyGreeterDriver extends AutoCloseable {
    Result<GoToMyGreeterResponse, SystemError> goToMyGreeter(GoToMyGreeterRequest request);

    /** Greets the user with this id: "Hello, <name>!", the name being what JSONPlaceholder has for the id. */
    Result<GreetResponse, SystemError> greet(GreetRequest request);
}
