package com.mycompany.mygreeter.testkit.dsl.core.scenario;

import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;

public class ExecutionResultBuilder<R, V extends ResponseVerification<R>> {
    private final UseCaseResult<R, V> result;
    private String userId;

    public ExecutionResultBuilder(UseCaseResult<R, V> result) {
        this.result = result;
    }

    public ExecutionResultBuilder<R, V> userId(String userId) {
        this.userId = userId;
        return this;
    }

    public ExecutionResult<R, V> build() {
        return new ExecutionResult<>(result, new ExecutionResultContext(userId));
    }
}
