package com.company.platform.watchdog.service;

import com.company.platform.watchdog.model.BindingRecoveryResult;

public class BindingRestartService {

    private final BindingControlClient bindingControlClient;

    public BindingRestartService(BindingControlClient bindingControlClient) {
        this.bindingControlClient = bindingControlClient;
    }

    public BindingRecoveryResult restartBinding(String bindingName) {
        return bindingControlClient.restartBinding(bindingName);
    }
}
