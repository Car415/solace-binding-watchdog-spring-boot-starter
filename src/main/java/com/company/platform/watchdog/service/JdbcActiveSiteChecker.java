package com.company.platform.watchdog.service;

import javax.sql.DataSource;

import com.company.platform.watchdog.config.WatchdogProperties;
import com.company.platform.watchdog.exception.WatchdogException;
import com.company.platform.watchdog.model.SiteRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

public class JdbcActiveSiteChecker implements ActiveSiteChecker {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcActiveSiteChecker.class);

    private final JdbcTemplate jdbcTemplate;
    private final WatchdogProperties properties;

    public JdbcActiveSiteChecker(DataSource dataSource, WatchdogProperties properties) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.properties = properties;
    }

    @Override
    public SiteRole getCurrentSiteRole() {
        if (!properties.getActiveSiteCheck().isEnabled()) {
            return SiteRole.ACTIVE;
        }

        try {
            Object result = jdbcTemplate.queryForObject(properties.getActiveSiteCheck().getSql(), Object.class);
            String actual = result == null ? "null" : String.valueOf(result).trim();
            String expectedActive = properties.getActiveSiteCheck().getActiveWhenResultIs();
            boolean active = expectedActive != null && expectedActive.equalsIgnoreCase(actual);
            LOGGER.debug("Active-site SQL returned [{}], active when result is [{}]", actual, expectedActive);
            return active ? SiteRole.ACTIVE : SiteRole.STANDBY;
        } catch (Exception ex) {
            throw new WatchdogException("Failed to determine current site role using JDBC", ex);
        }
    }
}
