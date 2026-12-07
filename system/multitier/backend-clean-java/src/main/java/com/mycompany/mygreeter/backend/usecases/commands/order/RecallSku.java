package com.mycompany.mygreeter.backend.usecases.commands.order;

import com.mycompany.mygreeter.backend.domain.repositories.OrderRepository;
import com.mycompany.mygreeter.backend.domain.values.Sku;
import com.mycompany.mygreeter.backend.common.Result;
import com.mycompany.mygreeter.backend.usecases.UseCase;
import com.mycompany.mygreeter.backend.usecases.UseCaseError;

public class RecallSku implements UseCase<RecallSkuRequest, RecallSkuResponse> {

    private final OrderRepository orderRepository;

    public RecallSku(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Result<RecallSkuResponse, UseCaseError> execute(RecallSkuRequest request) {
        var sku = request.sku();
        if (sku == null || sku.trim().isEmpty()) {
            return Result.err(new UseCaseError.Invalid(Sku.FIELD_NAME, "SKU must not be empty"));
        }

        return Result.ok(new RecallSkuResponse(sku, orderRepository.cancelOutstandingForSku(Sku.of(sku))));
    }
}
