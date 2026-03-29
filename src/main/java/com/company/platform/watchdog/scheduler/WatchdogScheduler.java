package com.company.platform.watchdog.scheduler;

import com.company.platform.watchdog.service.WatchdogService;
import org.springframework.scheduling.annotation.Scheduled;

public class WatchdogScheduler {

    private final WatchdogService watchdogService;

    public WatchdogScheduler(WatchdogService watchdogService) {
        this.watchdogService = watchdogService;
    }

    @Scheduled(initialDelayString = "${watchdog.initial-delay-ms:15000}",
               fixedDelayString = "${watchdog.fixed-delay-ms:30000}")
    public void run() {
        watchdogService.runOnce();
    }
}
