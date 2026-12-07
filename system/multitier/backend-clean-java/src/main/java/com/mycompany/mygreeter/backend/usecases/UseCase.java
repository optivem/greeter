package com.mycompany.mygreeter.backend.usecases;

import com.mycompany.mygreeter.backend.common.Result;

public interface UseCase<TRequest, TResponse> {

    Result<TResponse, UseCaseError> execute(TRequest request);
}
