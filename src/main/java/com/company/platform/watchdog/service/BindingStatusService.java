package com.company.platform.watchdog.service;

import com.company.platform.watchdog.model.BindingCheckResult;

public class BindingStatusService {

    private final BindingControlClient bindingControlClient;

    public BindingStatusService(BindingControlClient bindingControlClient) {
        this.bindingControlClient = bindingControlClient;
    }

    public BindingCheckResult checkBinding(String bindingName) {
        return bindingControlClient.getBindingStatus(bindingName);
    }
}
