package com.marketingkit.linkgo.infrastructure.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import io.prometheus.client.Collector;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.GaugeMetricFamily;
import io.prometheus.client.Histogram;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import org.springframework.util.ReflectionUtils;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HikariCP Prometheus Metrics Configuration
 * Integrates BeanPostProcessor and Collector for complete monitoring
 */
@Slf4j
@Configuration
@ConditionalOnClass({HikariDataSource.class, Collector.class})
public class HikariMetricsConfig extends Collector implements BeanPostProcessor, Ordered {

    private final Map<String, HikariDataSource> hikariDataSources = new ConcurrentHashMap<>();
    
    private static Histogram connectionCreation;
    private static Histogram connectionUsage;
    private static Histogram connectionAcquired;
    private static boolean initialized = false;

    static {
        try {
            connectionCreation = Histogram.build()
                    .name("hikaricp_connection_creation_millis")
                    .help("Connection creation time in milliseconds")
                    .labelNames("pool")
                    .buckets(1, 2, 5, 10, 20, 50, 100, 200, 500, 1000)
                    .register();

            connectionUsage = Histogram.build()
                    .name("hikaricp_connection_usage_millis")
                    .help("Connection usage time in milliseconds")
                    .labelNames("pool")
                    .buckets(1, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000)
                    .register();

            connectionAcquired = Histogram.build()
                    .name("hikaricp_connection_acquired_nanos")
                    .help("Connection acquired time in nanoseconds")
                    .labelNames("pool")
                    .buckets(1000000, 5000000, 10000000, 25000000, 50000000, 100000000, 250000000, 500000000, 1000000000)
                    .register();

            initialized = true;
            log.info("HikariCP Prometheus metrics registered");
        } catch (Exception e) {
            log.error("Failed to register HikariCP metrics: {}", e.getMessage());
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (!initialized) {
            return bean;
        }

        if (bean instanceof DynamicRoutingDataSource) {
            configureDynamicDataSources((DynamicRoutingDataSource) bean);
            if (!hikariDataSources.isEmpty()) {
                this.register();
            }
        } else if (bean instanceof HikariDataSource) {
            configureHikariDataSource((HikariDataSource) bean, beanName);
        }
        
        return bean;
    }

    private void configureDynamicDataSources(DynamicRoutingDataSource dynamicDataSource) {
        try {
            Field field = DynamicRoutingDataSource.class.getDeclaredField("dataSourceMap");
            ReflectionUtils.makeAccessible(field);
            @SuppressWarnings("unchecked")
            Map<String, DataSource> dataSourceMap = (Map<String, DataSource>) ReflectionUtils.getField(field, dynamicDataSource);

            if (dataSourceMap != null) {
                for (Map.Entry<String, DataSource> entry : dataSourceMap.entrySet()) {
                    DataSource ds = entry.getValue();
                    HikariDataSource hikariDs = (ds instanceof HikariDataSource) ? 
                        (HikariDataSource) ds : extractHikariDataSource(ds);
                    
                    if (hikariDs != null) {
                        hikariDataSources.put(entry.getKey(), hikariDs);
                        configureHikariDataSource(hikariDs, entry.getKey());
                    }
                }
                log.info("Configured {} HikariCP datasources", hikariDataSources.size());
            }
        } catch (Exception e) {
            log.warn("Failed to configure dynamic datasources: {}", e.getMessage());
        }
    }

    private HikariDataSource extractHikariDataSource(DataSource dataSource) {
        try {
            for (Field field : dataSource.getClass().getDeclaredFields()) {
                ReflectionUtils.makeAccessible(field);
                Object value = ReflectionUtils.getField(field, dataSource);
                if (value instanceof HikariDataSource) {
                    return (HikariDataSource) value;
                }
            }
        } catch (Exception e) {
            log.warn("extractHikariDataSource failed: {}", e.getMessage());
        }
        return null;
    }

    private void configureHikariDataSource(HikariDataSource hikariDataSource, String poolName) {
        try {
            if (hikariDataSource.getMetricsTrackerFactory() != null) {
                return;
            }

            hikariDataSource.setMetricsTrackerFactory(
                new HikariPrometheusMetricsTrackerFactory(
                    poolName, connectionCreation, connectionUsage, connectionAcquired
                )
            );
            
            log.info("Configured metrics for pool: {}", poolName);
        } catch (Exception e) {
            log.warn("Failed to configure pool {}: {}", poolName, e.getMessage());
        }
    }

    @Override
    public List<MetricFamilySamples> collect() {
        List<MetricFamilySamples> mfs = new ArrayList<>();
        if (hikariDataSources.isEmpty()) {
            return mfs;
        }

        GaugeMetricFamily connections = new GaugeMetricFamily(
                "hikaricp_connections", "Total connections", Collections.singletonList("pool"));
        GaugeMetricFamily activeConnections = new GaugeMetricFamily(
                "hikaricp_active_connections", "Active connections", Collections.singletonList("pool"));
        GaugeMetricFamily idleConnections = new GaugeMetricFamily(
                "hikaricp_idle_connections", "Idle connections", Collections.singletonList("pool"));
        GaugeMetricFamily pendingThreads = new GaugeMetricFamily(
                "hikaricp_pending_threads", "Threads awaiting connection", Collections.singletonList("pool"));
        GaugeMetricFamily maxConnections = new GaugeMetricFamily(
                "hikaricp_max_connections", "Maximum pool size", Collections.singletonList("pool"));
        GaugeMetricFamily minConnections = new GaugeMetricFamily(
                "hikaricp_min_connections", "Minimum idle connections", Collections.singletonList("pool"));

        for (Map.Entry<String, HikariDataSource> entry : hikariDataSources.entrySet()) {
            String poolName = entry.getKey();
            HikariDataSource hikariDs = entry.getValue();

            try {
                HikariPoolMXBean poolMxBean = hikariDs.getHikariPoolMXBean();
                if (poolMxBean != null) {
                    connections.addMetric(Collections.singletonList(poolName), poolMxBean.getTotalConnections());
                    activeConnections.addMetric(Collections.singletonList(poolName), poolMxBean.getActiveConnections());
                    idleConnections.addMetric(Collections.singletonList(poolName), poolMxBean.getIdleConnections());
                    pendingThreads.addMetric(Collections.singletonList(poolName), poolMxBean.getThreadsAwaitingConnection());
                }
                maxConnections.addMetric(Collections.singletonList(poolName), hikariDs.getMaximumPoolSize());
                minConnections.addMetric(Collections.singletonList(poolName), hikariDs.getMinimumIdle());
            } catch (Exception e) {
                log.debug("Failed to collect metrics for pool {}: {}", poolName, e.getMessage());
            }
        }

        mfs.add(connections);
        mfs.add(activeConnections);
        mfs.add(idleConnections);
        mfs.add(pendingThreads);
        mfs.add(maxConnections);
        mfs.add(minConnections);

        return mfs;
    }
}

