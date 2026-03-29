package com.company.platform.watchdog.exception;

public class BindingRecoveryException extends RuntimeException {

    public BindingRecoveryException(String message) {
        super(message);
    }

    public BindingRecoveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
