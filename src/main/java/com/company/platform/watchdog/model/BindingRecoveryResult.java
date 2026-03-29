package com.company.platform.watchdog.model;

public class BindingRecoveryResult {

    private final String bindingName;
    private final boolean attempted;
    private final boolean success;
    private final String detail;

    public BindingRecoveryResult(String bindingName, boolean attempted, boolean success, String detail) {
        this.bindingName = bindingName;
        this.attempted = attempted;
        this.success = success;
        this.detail = detail;
    }

    public String getBindingName() {
        return bindingName;
    }

    public boolean isAttempted() {
        return attempted;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getDetail() {
        return detail;
    }
}
