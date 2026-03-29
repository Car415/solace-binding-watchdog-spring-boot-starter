package com.company.platform.watchdog.autoconfigure;

import javax.sql.DataSource;

import com.company.platform.watchdog.actuator.WatchdogEndpoint;
import com.company.platform.watchdog.config.WatchdogProperties;
import com.company.platform.watchdog.scheduler.WatchdogScheduler;
import com.company.platform.watchdog.service.ActiveSiteChecker;
import com.company.platform.watchdog.service.BindingControlClient;
import com.company.platform.watchdog.service.BindingRestartService;
import com.company.platform.watchdog.service.BindingStatusService;
import com.company.platform.watchdog.service.JdbcActiveSiteChecker;
import com.company.platform.watchdog.service.RecoveryGuardService;
import com.company.platform.watchdog.service.ReflectionBasedBindingControlClient;
import com.company.platform.watchdog.service.WatchdogService;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnClass(DataSource.class)
@EnableConfigurationProperties(WatchdogProperties.class)
public class WatchdogAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    @ConditionalOnBean(DataSource.class)
    public ActiveSiteChecker activeSiteChecker(DataSource dataSource, WatchdogProperties watchdogProperties) {
        return new JdbcActiveSiteChecker(dataSource, watchdogProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public BindingControlClient bindingControlClient(ApplicationContext applicationContext) {
        return new ReflectionBasedBindingControlClient(applicationContext);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public BindingStatusService bindingStatusService(BindingControlClient bindingControlClient) {
        return new BindingStatusService(bindingControlClient);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public BindingRestartService bindingRestartService(BindingControlClient bindingControlClient) {
        return new BindingRestartService(bindingControlClient);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public RecoveryGuardService recoveryGuardService(WatchdogProperties watchdogProperties) {
        return new RecoveryGuardService(watchdogProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public WatchdogService watchdogService(WatchdogProperties watchdogProperties,
                                           ActiveSiteChecker activeSiteChecker,
                                           BindingStatusService bindingStatusService,
                                           BindingRestartService bindingRestartService,
                                           RecoveryGuardService recoveryGuardService) {
        return new WatchdogService(
                watchdogProperties,
                activeSiteChecker,
                bindingStatusService,
                bindingRestartService,
                recoveryGuardService);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean
    public WatchdogScheduler watchdogScheduler(WatchdogService watchdogService) {
        return new WatchdogScheduler(watchdogService);
    }

    @Bean
    @ConditionalOnProperty(prefix = "watchdog", name = "enabled", havingValue = "true")
    @ConditionalOnAvailableEndpoint
    public WatchdogEndpoint watchdogEndpoint(WatchdogService watchdogService, WatchdogProperties watchdogProperties) {
        return new WatchdogEndpoint(watchdogService, watchdogProperties);
    }
}
