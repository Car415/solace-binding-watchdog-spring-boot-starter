package com.company.platform.watchdog.config;

public class ActiveSiteCheckProperties {

    private boolean enabled = true;
    private String sql = "select pg_is_in_recovery()";
    private String activeWhenResultIs = "false";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    public String getActiveWhenResultIs() {
        return activeWhenResultIs;
    }

    public void setActiveWhenResultIs(String activeWhenResultIs) {
        this.activeWhenResultIs = activeWhenResultIs;
    }
}
