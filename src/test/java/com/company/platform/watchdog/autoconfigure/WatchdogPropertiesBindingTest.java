package com.company.platform.watchdog.autoconfigure;

import com.company.platform.watchdog.config.WatchdogProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.mock.env.MockEnvironment;

class WatchdogPropertiesBindingTest {

    @Test
    void shouldBindBasicProperties() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("watchdog.enabled", "true");
        environment.setProperty("watchdog.fixed-delay-ms", "45000");
        environment.setProperty("watchdog.initial-delay-ms", "10000");
        environment.setProperty("watchdog.binding-names[0]", "input");

        Binder binder = new Binder(ConfigurationPropertySources.get(environment));
        WatchdogProperties properties = binder.bind("watchdog", WatchdogProperties.class).get();

        Assertions.assertTrue(properties.isEnabled());
        Assertions.assertEquals(45000L, properties.getFixedDelayMs());
        Assertions.assertEquals(10000L, properties.getInitialDelayMs());
        Assertions.assertEquals("input", properties.getBindingNames().get(0));
    }
}
