package com.company.platform.watchdog.service;

import com.company.platform.watchdog.model.SiteRole;

public interface ActiveSiteChecker {
    SiteRole getCurrentSiteRole();
}
