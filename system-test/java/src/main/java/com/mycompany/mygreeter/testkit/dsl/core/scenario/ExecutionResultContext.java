package com.mycompany.mygreeter.testkit.dsl.core.scenario;

/** What the executed When step was about, for the Then steps that follow it. */
public class ExecutionResultContext {
    private static final ExecutionResultContext EMPTY = new ExecutionResultContext(null);

    private final String userId;

    public ExecutionResultContext(String userId) {
        this.userId = userId;
    }

    public static ExecutionResultContext empty() {
        return EMPTY;
    }

    public String getUserId() {
        return userId;
    }
}
