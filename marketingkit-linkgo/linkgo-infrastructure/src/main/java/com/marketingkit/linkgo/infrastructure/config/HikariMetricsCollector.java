package com.marketingkit.linkgo.infrastructure.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import io.prometheus.client.Collector;
import io.prometheus.client.GaugeMetricFamily;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HikariCP Prometheus Metrics Collector
 */
@Configuration
@ConditionalOnClass({HikariDataSource.class, Collector.class})
public class HikariMetricsCollector extends Collector implements ApplicationListener<ContextRefreshedEvent> {

    private final Map<String, HikariDataSource> hikariDataSources = new ConcurrentHashMap<>();
    private boolean registered = false;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (registered) {
            return;
        }

        try {
            Map<String, DataSource> dataSourceBeans = event.getApplicationContext().getBeansOfType(DataSource.class);

            for (Map.Entry<String, DataSource> entry : dataSourceBeans.entrySet()) {
                DataSource dataSource = entry.getValue();

                if (dataSource instanceof DynamicRoutingDataSource) {
                    discoverDynamicDataSources((DynamicRoutingDataSource) dataSource);
                } else if (dataSource instanceof HikariDataSource) {
                    hikariDataSources.put(entry.getKey(), (HikariDataSource) dataSource);
                }
            }

            if (!hikariDataSources.isEmpty()) {
                this.register();
                registered = true;
            }
        } catch (Exception ignored) {
        }
    }

    private void discoverDynamicDataSources(DynamicRoutingDataSource dynamicDataSource) {
        try {
            Field field = DynamicRoutingDataSource.class.getDeclaredField("dataSourceMap");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, DataSource> dataSourceMap = (Map<String, DataSource>) field.get(dynamicDataSource);

            if (dataSourceMap != null) {
                for (Map.Entry<String, DataSource> entry : dataSourceMap.entrySet()) {
                    HikariDataSource hikariDs = extractHikariDataSource(entry.getValue());
                    if (hikariDs != null) {
                        hikariDataSources.put(entry.getKey(), hikariDs);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private HikariDataSource extractHikariDataSource(DataSource dataSource) {
        if (dataSource instanceof HikariDataSource) {
            return (HikariDataSource) dataSource;
        }

        try {
            String[] fieldNames = {"realDataSource", "dataSource", "delegate", "targetDataSource"};
            Class<?> clazz = dataSource.getClass();

            for (String fieldName : fieldNames) {
                try {
                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    Object value = field.get(dataSource);
                    if (value instanceof HikariDataSource) {
                        return (HikariDataSource) value;
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }

            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(dataSource);
                    if (value instanceof HikariDataSource) {
                        return (HikariDataSource) value;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    @Override
    public List<MetricFamilySamples> collect() {
        List<MetricFamilySamples> mfs = new ArrayList<>();

        if (hikariDataSources.isEmpty()) {
            return mfs;
        }

        try {
            GaugeMetricFamily activeConnections = new GaugeMetricFamily(
                    "hikaricp_active_connections",
                    "Active connections",
                    Collections.singletonList("pool"));

            GaugeMetricFamily idleConnections = new GaugeMetricFamily(
                    "hikaricp_idle_connections",
                    "Idle connections",
                    Collections.singletonList("pool"));

            GaugeMetricFamily totalConnections = new GaugeMetricFamily(
                    "hikaricp_total_connections",
                    "Total connections",
                    Collections.singletonList("pool"));

            GaugeMetricFamily pendingThreads = new GaugeMetricFamily(
                    "hikaricp_pending_threads",
                    "Threads awaiting connection",
                    Collections.singletonList("pool"));

            GaugeMetricFamily maxConnections = new GaugeMetricFamily(
                    "hikaricp_max_connections",
                    "Maximum pool size",
                    Collections.singletonList("pool"));

            GaugeMetricFamily minConnections = new GaugeMetricFamily(
                    "hikaricp_min_connections",
                    "Minimum idle connections",
                    Collections.singletonList("pool"));

            for (Map.Entry<String, HikariDataSource> entry : hikariDataSources.entrySet()) {
                String poolName = entry.getKey();
                HikariDataSource hikariDs = entry.getValue();

                try {
                    HikariPoolMXBean poolMxBean = hikariDs.getHikariPoolMXBean();
                    if (poolMxBean != null) {
                        activeConnections.addMetric(Collections.singletonList(poolName), 
                                poolMxBean.getActiveConnections());
                        idleConnections.addMetric(Collections.singletonList(poolName), 
                                poolMxBean.getIdleConnections());
                        totalConnections.addMetric(Collections.singletonList(poolName), 
                                poolMxBean.getTotalConnections());
                        pendingThreads.addMetric(Collections.singletonList(poolName), 
                                poolMxBean.getThreadsAwaitingConnection());
                    }

                    maxConnections.addMetric(Collections.singletonList(poolName), 
                            hikariDs.getMaximumPoolSize());
                    minConnections.addMetric(Collections.singletonList(poolName), 
                            hikariDs.getMinimumIdle());

                } catch (Exception ignored) {
                }
            }

            mfs.add(activeConnections);
            mfs.add(idleConnections);
            mfs.add(totalConnections);
            mfs.add(pendingThreads);
            mfs.add(maxConnections);
            mfs.add(minConnections);

        } catch (Exception ignored) {
        }

        return mfs;
    }
}
