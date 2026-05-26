package com.tcs.lms.analytics.scheduler;

import com.tcs.lms.analytics.service.AnalyticsComputeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Drives the nightly analytics batch (spec D-08).
 *
 * <p>The {@code @Scheduled} cron is configured via
 * {@code analytics.scheduler.cron} (default {@code 0 0 0 * * *} - midnight every
 * day). The actual aggregation lives in {@link AnalyticsComputeService}; this
 * class is only the trigger, keeping scheduling concerns separate from compute
 * logic.</p>
 *
 * <p>On application startup an optional warm-up run is fired (guarded by
 * {@code analytics.scheduler.run-on-startup}) so the Spotlight widget has data
 * to show before the first midnight, which is useful in demos. It is best-effort:
 * if downstream services are not up yet, the run logs and is skipped.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsScheduler {

    private final AnalyticsComputeService computeService;

    @Value("${analytics.scheduler.run-on-startup:false}")
    private boolean runOnStartup;

    /**
     * Nightly aggregation. Cron is externalised so it can be tuned per
     * environment without code changes (spec NFR / Section 8).
     */
    @Scheduled(cron = "${analytics.scheduler.cron:0 0 0 * * *}")
    public void nightlyJob() {
        log.info("Scheduled trigger fired: running nightly analytics");
        computeService.runNightlyAnalytics();
    }

    /**
     * Optional warm-up so there is data immediately after boot. Disabled by
     * default; enable with analytics.scheduler.run-on-startup=true.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        if (!runOnStartup) {
            log.info("Startup analytics run disabled (analytics.scheduler.run-on-startup=false)");
            return;
        }
        log.info("Startup warm-up: running nightly analytics once");
        try {
            computeService.runNightlyAnalytics();
        } catch (Exception e) {
            log.warn("Startup analytics run skipped (downstream services may not be ready): {}",
                    e.getMessage());
        }
    }
}
