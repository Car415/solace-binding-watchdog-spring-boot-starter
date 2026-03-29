package com.company.platform.watchdog.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "watchdog")
public class WatchdogProperties {

    private boolean enabled = false;
    private long fixedDelayMs = 30000L;
    private long initialDelayMs = 15000L;
    private List<String> bindingNames = new ArrayList<String>();
    private ActiveSiteCheckProperties activeSiteCheck = new ActiveSiteCheckProperties();
    private RecoveryProperties recovery = new RecoveryProperties();
    private LoggingProperties logging = new LoggingProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getFixedDelayMs() {
        return fixedDelayMs;
    }

    public void setFixedDelayMs(long fixedDelayMs) {
        this.fixedDelayMs = fixedDelayMs;
    }

    public long getInitialDelayMs() {
        return initialDelayMs;
    }

    public void setInitialDelayMs(long initialDelayMs) {
        this.initialDelayMs = initialDelayMs;
    }

    public List<String> getBindingNames() {
        return bindingNames;
    }

    public void setBindingNames(List<String> bindingNames) {
        this.bindingNames = bindingNames;
    }

    public ActiveSiteCheckProperties getActiveSiteCheck() {
        return activeSiteCheck;
    }

    public void setActiveSiteCheck(ActiveSiteCheckProperties activeSiteCheck) {
        this.activeSiteCheck = activeSiteCheck;
    }

    public RecoveryProperties getRecovery() {
        return recovery;
    }

    public void setRecovery(RecoveryProperties recovery) {
        this.recovery = recovery;
    }

    public LoggingProperties getLogging() {
        return logging;
    }

    public void setLogging(LoggingProperties logging) {
        this.logging = logging;
    }

    public static class RecoveryProperties {
        private boolean enabled = true;
        private int maxAttemptsPerCycle = 1;
        private long cooldownMs = 60000L;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxAttemptsPerCycle() {
            return maxAttemptsPerCycle;
        }

        public void setMaxAttemptsPerCycle(int maxAttemptsPerCycle) {
            this.maxAttemptsPerCycle = maxAttemptsPerCycle;
        }

        public long getCooldownMs() {
            return cooldownMs;
        }

        public void setCooldownMs(long cooldownMs) {
            this.cooldownMs = cooldownMs;
        }
    }

    public static class LoggingProperties {
        private boolean logRunningBinding = false;

        public boolean isLogRunningBinding() {
            return logRunningBinding;
        }

        public void setLogRunningBinding(boolean logRunningBinding) {
            this.logRunningBinding = logRunningBinding;
        }
    }
}
