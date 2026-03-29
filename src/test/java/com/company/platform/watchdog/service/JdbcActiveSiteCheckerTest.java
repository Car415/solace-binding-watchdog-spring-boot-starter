package com.company.platform.watchdog.service;

import javax.sql.DataSource;

import com.company.platform.watchdog.config.WatchdogProperties;
import com.company.platform.watchdog.model.SiteRole;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class JdbcActiveSiteCheckerTest {

    @Test
    void shouldReturnActiveWhenSqlMatchesConfiguredActiveValue() {
        DriverManagerDataSource dataSource = buildH2DataSource();
        WatchdogProperties properties = new WatchdogProperties();
        properties.getActiveSiteCheck().setSql("select 'false'");
        properties.getActiveSiteCheck().setActiveWhenResultIs("false");

        JdbcActiveSiteChecker checker = new JdbcActiveSiteChecker(dataSource, properties);

        Assertions.assertEquals(SiteRole.ACTIVE, checker.getCurrentSiteRole());
    }

    @Test
    void shouldReturnStandbyWhenSqlDoesNotMatchConfiguredActiveValue() {
        DriverManagerDataSource dataSource = buildH2DataSource();
        WatchdogProperties properties = new WatchdogProperties();
        properties.getActiveSiteCheck().setSql("select 'true'");
        properties.getActiveSiteCheck().setActiveWhenResultIs("false");

        JdbcActiveSiteChecker checker = new JdbcActiveSiteChecker(dataSource, properties);

        Assertions.assertEquals(SiteRole.STANDBY, checker.getCurrentSiteRole());
    }

    private DriverManagerDataSource buildH2DataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }
}
