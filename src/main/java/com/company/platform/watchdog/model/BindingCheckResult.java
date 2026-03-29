package com.company.platform.watchdog.model;

public class BindingCheckResult {

    private final String bindingName;
    private final BindingState bindingState;
    private final String detail;

    public BindingCheckResult(String bindingName, BindingState bindingState, String detail) {
        this.bindingName = bindingName;
        this.bindingState = bindingState;
        this.detail = detail;
    }

    public String getBindingName() {
        return bindingName;
    }

    public BindingState getBindingState() {
        return bindingState;
    }

    public String getDetail() {
        return detail;
    }
}
