package edu.northeastern.cloudnativeapp.service;

import com.timgroup.statsd.NonBlockingStatsDClientBuilder;
import com.timgroup.statsd.StatsDClient;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Thin wrapper around the StatsD client.
 * The CloudWatch agent collects metrics from UDP port 8125 and forwards
 * them to CloudWatch under the namespace CSYE6225/WebApp.
 *
 * Usage:
 *   metrics.count("api.user.get");
 *   long start = System.currentTimeMillis();
 *   // ... do work ...
 *   metrics.timing("api.user.get.duration", System.currentTimeMillis() - start);
 */
@Service
public class MetricsService {

    private static final Logger log = LoggerFactory.getLogger(MetricsService.class);

    private final StatsDClient statsd;

    public MetricsService() {
        this.statsd = new NonBlockingStatsDClientBuilder()
                .prefix("csye6225")      // all metric names will be prefixed
                .hostname("localhost")
                .port(8125)              // default StatsD UDP port
                .build();
        log.info("StatsD metrics client initialized on localhost:8125");
    }

    /** Increment a counter metric by 1. Call once per API invocation. */
    public void count(String metricName) {
        try {
            statsd.incrementCounter(metricName);
        } catch (Exception e) {
            log.warn("Failed to send count metric '{}': {}", metricName, e.getMessage());
        }
    }

    /** Record a timing value in milliseconds. */
    public void timing(String metricName, long durationMs) {
        try {
            statsd.recordExecutionTime(metricName, durationMs);
        } catch (Exception e) {
            log.warn("Failed to send timing metric '{}': {}", metricName, e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        statsd.close();
    }
}
