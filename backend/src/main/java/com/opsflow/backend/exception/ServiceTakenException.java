package com.opsflow.backend.exception;

public class ServiceTakenException extends RuntimeException {
    public ServiceTakenException(String message) {
        super(message);
    }
}
