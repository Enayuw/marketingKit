package com.marketingkit.linkgo.infrastructure.config;

import com.zaxxer.hikari.metrics.IMetricsTracker;
import io.prometheus.client.Histogram;
import lombok.extern.slf4j.Slf4j;

/**
 * HikariCP Prometheus Metrics Tracker for real-time connection metrics
 */
@Slf4j
public class HikariPrometheusMetricsTracker implements IMetricsTracker {

    private final Histogram connectionCreation;
    private final Histogram connectionUsage;
    private final Histogram connectionAcquired;
    private final String poolName;

    public HikariPrometheusMetricsTracker(String poolName, 
                                          Histogram connectionCreation,
                                          Histogram connectionUsage,
                                          Histogram connectionAcquired) {
        this.poolName = poolName;
        this.connectionCreation = connectionCreation;
        this.connectionUsage = connectionUsage;
        this.connectionAcquired = connectionAcquired;
        log.info("HikariPrometheusMetricsTracker created for pool: {}", poolName);
    }

    @Override
    public void recordConnectionCreatedMillis(long connectionCreatedMillis) {
        log.debug("Recording connection creation: {} ms for pool: {}", connectionCreatedMillis, poolName);
        connectionCreation.labels(poolName).observe(connectionCreatedMillis);
    }

    @Override
    public void recordConnectionAcquiredNanos(long elapsedAcquiredNanos) {
        log.debug("Recording connection acquired: {} ns for pool: {}", elapsedAcquiredNanos, poolName);
        connectionAcquired.labels(poolName).observe(elapsedAcquiredNanos);
    }

    @Override
    public void recordConnectionUsageMillis(long elapsedBorrowedMillis) {
        log.debug("Recording connection usage: {} ms for pool: {}", elapsedBorrowedMillis, poolName);
        connectionUsage.labels(poolName).observe(elapsedBorrowedMillis);
    }

    @Override
    public void recordConnectionTimeout() {
        log.warn("Connection timeout recorded for pool: {}", poolName);
    }

    @Override
    public void close() {
        log.info("HikariPrometheusMetricsTracker closed for pool: {}", poolName);
    }
}

