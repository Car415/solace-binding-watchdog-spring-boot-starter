package com.company.platform.watchdog.actuator;

import java.util.LinkedHashMap;
import java.util.Map;

import com.company.platform.watchdog.config.WatchdogProperties;
import com.company.platform.watchdog.model.WatchdogRunResult;
import com.company.platform.watchdog.service.WatchdogService;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;

@Endpoint(id = "watchdog")
public class WatchdogEndpoint {

    private final WatchdogService watchdogService;
    private final WatchdogProperties watchdogProperties;

    public WatchdogEndpoint(WatchdogService watchdogService, WatchdogProperties watchdogProperties) {
        this.watchdogService = watchdogService;
        this.watchdogProperties = watchdogProperties;
    }

    @ReadOperation
    public Map<String, Object> status() {
        WatchdogRunResult lastRun = watchdogService.getLastRunResult();
        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("enabled", Boolean.valueOf(watchdogProperties.isEnabled()));
        response.put("bindings", watchdogProperties.getBindingNames());
        response.put("fixedDelayMs", Long.valueOf(watchdogProperties.getFixedDelayMs()));
        response.put("initialDelayMs", Long.valueOf(watchdogProperties.getInitialDelayMs()));
        response.put("lastRunAt", String.valueOf(lastRun.getRunAt()));
        response.put("lastSiteRole", String.valueOf(lastRun.getSiteRole()));
        response.put("lastSummary", lastRun.getSummary());
        response.put("lastSkipped", Boolean.valueOf(lastRun.isSkipped()));
        response.put("bindingChecks", lastRun.getBindingChecks());
        response.put("recoveryResults", lastRun.getRecoveryResults());
        return response;
    }
}
