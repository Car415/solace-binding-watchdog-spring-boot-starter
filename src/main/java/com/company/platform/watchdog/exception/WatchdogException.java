package com.company.platform.watchdog.exception;

public class WatchdogException extends RuntimeException {

    public WatchdogException(String message) {
        super(message);
    }

    public WatchdogException(String message, Throwable cause) {
        super(message, cause);
    }
}
