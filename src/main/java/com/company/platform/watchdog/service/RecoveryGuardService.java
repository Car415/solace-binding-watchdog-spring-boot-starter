package com.company.platform.watchdog.service;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.company.platform.watchdog.config.WatchdogProperties;

public class RecoveryGuardService {

    private final WatchdogProperties properties;
    private final Clock clock;
    private final Map<String, Long> lastRecoveryAttemptTimes = new ConcurrentHashMap<String, Long>();

    public RecoveryGuardService(WatchdogProperties properties) {
        this(properties, Clock.systemUTC());
    }

    RecoveryGuardService(WatchdogProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public boolean canAttemptRecovery(String bindingName) {
        long now = clock.millis();
        Long lastAttempt = lastRecoveryAttemptTimes.get(bindingName);
        if (lastAttempt == null) {
            return true;
        }
        return now - lastAttempt.longValue() >= properties.getRecovery().getCooldownMs();
    }

    public void recordRecoveryAttempt(String bindingName) {
        lastRecoveryAttemptTimes.put(bindingName, Long.valueOf(clock.millis()));
    }
}
