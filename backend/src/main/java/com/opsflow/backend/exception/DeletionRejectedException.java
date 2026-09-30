package com.opsflow.backend.exception;

public class DeletionRejectedException extends RuntimeException {
    public DeletionRejectedException(String message) {
        super(message);
    }
}
