package com.devsquad.backend.runtime;

public class AgentRuntimeException extends RuntimeException {

    public enum Reason {
        TIMEOUT,
        UNAVAILABLE,
        INVALID_RESPONSE,
        REJECTED
    }

    private final Reason reason;

    public AgentRuntimeException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
