package com.marketingkit.linkgo.infrastructure.config;

import com.zaxxer.hikari.metrics.IMetricsTracker;
import io.prometheus.client.Histogram;

/**
 * HikariCP Prometheus Metrics Tracker
 */
public class HikariPrometheusMetricsTracker implements IMetricsTracker {

    private final String poolName;
    private final Histogram connectionCreation;
    private final Histogram connectionUsage;
    private final Histogram connectionAcquired;

    public HikariPrometheusMetricsTracker(String poolName,
                                          Histogram connectionCreation,
                                          Histogram connectionUsage,
                                          Histogram connectionAcquired) {
        this.poolName = poolName;
        this.connectionCreation = connectionCreation;
        this.connectionUsage = connectionUsage;
        this.connectionAcquired = connectionAcquired;
    }

    @Override
    public void recordConnectionCreatedMillis(long connectionCreatedMillis) {
        connectionCreation.labels(poolName).observe(connectionCreatedMillis);
    }

    @Override
    public void recordConnectionAcquiredNanos(long elapsedAcquiredNanos) {
        connectionAcquired.labels(poolName).observe(elapsedAcquiredNanos);
    }

    @Override
    public void recordConnectionUsageMillis(long elapsedBorrowedMillis) {
        connectionUsage.labels(poolName).observe(elapsedBorrowedMillis);
    }

    @Override
    public void recordConnectionTimeout() {
    }

    @Override
    public void close() {
    }
}

