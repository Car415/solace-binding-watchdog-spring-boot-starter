package com.company.platform.watchdog.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.company.platform.watchdog.config.WatchdogProperties;
import com.company.platform.watchdog.model.BindingCheckResult;
import com.company.platform.watchdog.model.BindingRecoveryResult;
import com.company.platform.watchdog.model.BindingState;
import com.company.platform.watchdog.model.SiteRole;
import com.company.platform.watchdog.model.WatchdogRunResult;
import com.company.platform.watchdog.util.SafeLogUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WatchdogService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WatchdogService.class);

    private final WatchdogProperties properties;
    private final ActiveSiteChecker activeSiteChecker;
    private final BindingStatusService bindingStatusService;
    private final BindingRestartService bindingRestartService;
    private final RecoveryGuardService recoveryGuardService;
    private final AtomicReference<WatchdogRunResult> lastRunResult = new AtomicReference<WatchdogRunResult>();

    public WatchdogService(WatchdogProperties properties,
                           ActiveSiteChecker activeSiteChecker,
                           BindingStatusService bindingStatusService,
                           BindingRestartService bindingRestartService,
                           RecoveryGuardService recoveryGuardService) {
        this.properties = properties;
        this.activeSiteChecker = activeSiteChecker;
        this.bindingStatusService = bindingStatusService;
        this.bindingRestartService = bindingRestartService;
        this.recoveryGuardService = recoveryGuardService;
    }

    public WatchdogRunResult runOnce() {
        if (!properties.isEnabled()) {
            WatchdogRunResult result = WatchdogRunResult.skipped(SiteRole.UNKNOWN, "Watchdog is disabled");
            lastRunResult.set(result);
            return result;
        }

        SiteRole siteRole = activeSiteChecker.getCurrentSiteRole();
        if (siteRole != SiteRole.ACTIVE) {
            WatchdogRunResult result = WatchdogRunResult.skipped(siteRole,
                    "Current site is not active. No binding recovery will be attempted.");
            lastRunResult.set(result);
            LOGGER.info("Watchdog skipped because site role is [{}]", siteRole);
            return result;
        }

        List<BindingCheckResult> checks = new ArrayList<BindingCheckResult>();
        List<BindingRecoveryResult> recoveries = new ArrayList<BindingRecoveryResult>();
        int attempts = 0;

        for (String bindingName : properties.getBindingNames()) {
            BindingCheckResult check = bindingStatusService.checkBinding(bindingName);
            checks.add(check);

            if (check.getBindingState() == BindingState.RUNNING) {
                if (properties.getLogging().isLogRunningBinding()) {
                    LOGGER.info("Binding [{}] is healthy and running", bindingName);
                }
                continue;
            }

            LOGGER.warn("Binding [{}] is not running. State=[{}], detail=[{}]",
                    bindingName,
                    check.getBindingState(),
                    SafeLogUtils.nullSafe(check.getDetail()));

            if (!properties.getRecovery().isEnabled()) {
                recoveries.add(new BindingRecoveryResult(bindingName, false, false,
                        "Recovery is disabled by configuration"));
                continue;
            }

            if (attempts >= properties.getRecovery().getMaxAttemptsPerCycle()) {
                recoveries.add(new BindingRecoveryResult(bindingName, false, false,
                        "Max recovery attempts reached for current cycle"));
                continue;
            }

            if (!recoveryGuardService.canAttemptRecovery(bindingName)) {
                recoveries.add(new BindingRecoveryResult(bindingName, false, false,
                        "Recovery cooldown is active"));
                continue;
            }

            recoveryGuardService.recordRecoveryAttempt(bindingName);
            BindingRecoveryResult recoveryResult = bindingRestartService.restartBinding(bindingName);
            recoveries.add(recoveryResult);
            attempts++;

            if (recoveryResult.isSuccess()) {
                LOGGER.info("Binding [{}] restart attempt succeeded: {}", bindingName, recoveryResult.getDetail());
            } else {
                LOGGER.warn("Binding [{}] restart attempt failed: {}", bindingName, recoveryResult.getDetail());
            }
        }

        WatchdogRunResult result = new WatchdogRunResult(
                Instant.now(),
                siteRole,
                false,
                "Watchdog cycle completed for bindings " + SafeLogUtils.nullSafeCollection(properties.getBindingNames()),
                checks,
                recoveries);
        lastRunResult.set(result);
        return result;
    }

    public WatchdogRunResult getLastRunResult() {
        WatchdogRunResult current = lastRunResult.get();
        if (current == null) {
            return new WatchdogRunResult(Instant.now(), SiteRole.UNKNOWN, true,
                    "Watchdog has not run yet",
                    Collections.<BindingCheckResult>emptyList(),
                    Collections.<BindingRecoveryResult>emptyList());
        }
        return current;
    }
}
