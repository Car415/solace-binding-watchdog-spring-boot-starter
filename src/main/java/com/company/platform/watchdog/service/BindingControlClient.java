package com.company.platform.watchdog.service;

import com.company.platform.watchdog.model.BindingCheckResult;
import com.company.platform.watchdog.model.BindingRecoveryResult;

public interface BindingControlClient {

    BindingCheckResult getBindingStatus(String bindingName);

    BindingRecoveryResult restartBinding(String bindingName);
}
