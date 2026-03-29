package com.company.platform.watchdog.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import com.company.platform.watchdog.config.WatchdogProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RecoveryGuardServiceTest {

    @Test
    void shouldBlockRecoveryDuringCooldownWindow() {
        WatchdogProperties properties = new WatchdogProperties();
        properties.getRecovery().setCooldownMs(60000L);

        MutableClock clock = new MutableClock(Instant.parse("2026-03-28T00:00:00Z"));
        RecoveryGuardService service = new RecoveryGuardService(properties, clock);

        Assertions.assertTrue(service.canAttemptRecovery("input"));
        service.recordRecoveryAttempt("input");
        Assertions.assertFalse(service.canAttemptRecovery("input"));

        clock.setInstant(Instant.parse("2026-03-28T00:01:01Z"));
        Assertions.assertTrue(service.canAttemptRecovery("input"));
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        private void setInstant(Instant instant) {
            this.instant = instant;
        }
    }
}
