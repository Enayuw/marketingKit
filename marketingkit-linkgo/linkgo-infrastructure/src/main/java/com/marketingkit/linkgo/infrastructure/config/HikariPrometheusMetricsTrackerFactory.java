package com.marketingkit.linkgo.infrastructure.config;

import com.zaxxer.hikari.metrics.IMetricsTracker;
import com.zaxxer.hikari.metrics.MetricsTrackerFactory;
import com.zaxxer.hikari.metrics.PoolStats;
import io.prometheus.client.Histogram;

/**
 * Factory for creating HikariCP Prometheus Metrics Trackers
 */
public class HikariPrometheusMetricsTrackerFactory implements MetricsTrackerFactory {

    private final Histogram connectionCreation;
    private final Histogram connectionUsage;
    private final Histogram connectionAcquired;
    private final String poolName;

    public HikariPrometheusMetricsTrackerFactory(String poolName,
                                                  Histogram connectionCreation,
                                                  Histogram connectionUsage,
                                                  Histogram connectionAcquired) {
        this.poolName = poolName;
        this.connectionCreation = connectionCreation;
        this.connectionUsage = connectionUsage;
        this.connectionAcquired = connectionAcquired;
    }

    @Override
    public IMetricsTracker create(String poolName, PoolStats poolStats) {
        return new HikariPrometheusMetricsTracker(
                this.poolName,
                connectionCreation,
                connectionUsage,
                connectionAcquired
        );
    }
}

