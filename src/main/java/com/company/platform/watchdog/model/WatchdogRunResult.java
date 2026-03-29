package com.company.platform.watchdog.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WatchdogRunResult {

    private final Instant runAt;
    private final SiteRole siteRole;
    private final boolean skipped;
    private final String summary;
    private final List<BindingCheckResult> bindingChecks;
    private final List<BindingRecoveryResult> recoveryResults;

    public WatchdogRunResult(Instant runAt,
                             SiteRole siteRole,
                             boolean skipped,
                             String summary,
                             List<BindingCheckResult> bindingChecks,
                             List<BindingRecoveryResult> recoveryResults) {
        this.runAt = runAt;
        this.siteRole = siteRole;
        this.skipped = skipped;
        this.summary = summary;
        this.bindingChecks = new ArrayList<BindingCheckResult>(bindingChecks);
        this.recoveryResults = new ArrayList<BindingRecoveryResult>(recoveryResults);
    }

    public static WatchdogRunResult skipped(SiteRole siteRole, String summary) {
        return new WatchdogRunResult(Instant.now(), siteRole, true, summary,
                Collections.<BindingCheckResult>emptyList(),
                Collections.<BindingRecoveryResult>emptyList());
    }

    public Instant getRunAt() {
        return runAt;
    }

    public SiteRole getSiteRole() {
        return siteRole;
    }

    public boolean isSkipped() {
        return skipped;
    }

    public String getSummary() {
        return summary;
    }

    public List<BindingCheckResult> getBindingChecks() {
        return Collections.unmodifiableList(bindingChecks);
    }

    public List<BindingRecoveryResult> getRecoveryResults() {
        return Collections.unmodifiableList(recoveryResults);
    }
}
