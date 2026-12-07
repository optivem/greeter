package com.mycompany.mygreeter.testkit.dsl.core.scenario.when.steps;

import static com.mycompany.mygreeter.testkit.dsl.core.scenario.ScenarioDefaults.DEFAULT_ORDER_NUMBER;

import com.mycompany.mygreeter.testkit.dsl.core.ScenarioDslImpl;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.UseCaseDsl;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResult;
import com.mycompany.mygreeter.testkit.dsl.core.scenario.ExecutionResultBuilder;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderResponse;
import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
import com.mycompany.mygreeter.testkit.dsl.port.when.steps.WhenViewOrder;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.ViewOrderVerification;

public class WhenViewOrderImpl extends BaseWhenStep<ViewOrderResponse, ViewOrderVerification> implements WhenViewOrder {
    private String orderNumber;
    private boolean signInWhenAsked;

    public WhenViewOrderImpl(UseCaseDsl app, ScenarioDslImpl scenario) {
        super(app, scenario);
        withOrderNumber(DEFAULT_ORDER_NUMBER);
    }

    public WhenViewOrderImpl withOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
        return this;
    }

    @Override
    public WhenViewOrderImpl withSignInWhenAsked() {
        this.signInWhenAsked = true;
        return this;
    }

    @Override
    protected ExecutionResult<ViewOrderResponse, ViewOrderVerification> execute(UseCaseDsl app) {
        var viewOrder = app.myGreeter(ChannelMode.DYNAMIC).viewOrder()
                .orderNumber(orderNumber);
        if (signInWhenAsked) {
            viewOrder.signInWhenAsked();
        }
        var result = viewOrder.execute();

        return new ExecutionResultBuilder<>(result)
                .orderNumber(orderNumber)
                .build();
    }
}
