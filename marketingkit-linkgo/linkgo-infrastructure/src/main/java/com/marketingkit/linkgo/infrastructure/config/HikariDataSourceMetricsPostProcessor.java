package com.marketingkit.linkgo.infrastructure.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.Histogram;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * HikariCP DataSource Post Processor to inject Prometheus metrics after pool initialization
 * Uses Ordered.LOWEST_PRECEDENCE to ensure it runs after DynamicDataSource is fully configured
 */
@Slf4j
@Configuration
@ConditionalOnClass({HikariDataSource.class, Histogram.class})
public class HikariDataSourceMetricsPostProcessor implements BeanPostProcessor, Ordered {

    private static Histogram connectionCreationGlobal;
    private static Histogram connectionUsageGlobal;
    private static Histogram connectionAcquiredGlobal;
    private static boolean metricsRegistered = false;

    static {
        try {
            connectionCreationGlobal = Histogram.build()
                    .name("hikaricp_connection_creation_millis")
                    .help("Connection creation time in milliseconds")
                    .labelNames("pool")
                    .buckets(1, 2, 5, 10, 20, 50, 100, 200, 500, 1000)
                    .register(CollectorRegistry.defaultRegistry);

            connectionUsageGlobal = Histogram.build()
                    .name("hikaricp_connection_usage_millis")
                    .help("Connection usage time in milliseconds")
                    .labelNames("pool")
                    .buckets(1, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000, 10000)
                    .register(CollectorRegistry.defaultRegistry);

            connectionAcquiredGlobal = Histogram.build()
                    .name("hikaricp_connection_acquired_nanos")
                    .help("Connection acquired time in nanoseconds")
                    .labelNames("pool")
                    .buckets(1000000, 5000000, 10000000, 25000000, 50000000, 100000000, 250000000, 500000000, 1000000000)
                    .register(CollectorRegistry.defaultRegistry);

            metricsRegistered = true;
            log.info("HikariCP Histogram metrics registered successfully");
        } catch (Exception e) {
            log.error("Failed to register HikariCP metrics", e);
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (!metricsRegistered) {
            return bean;
        }

        if (bean instanceof DynamicRoutingDataSource) {
            log.info("Found DynamicRoutingDataSource bean: {}", beanName);
            configureDynamicDataSources((DynamicRoutingDataSource) bean);
        } else if (bean instanceof HikariDataSource) {
            log.info("Found HikariDataSource bean: {}", beanName);
            configureHikariMetrics((HikariDataSource) bean, beanName);
        }
        
        return bean;
    }

    private void configureDynamicDataSources(DynamicRoutingDataSource dynamicDataSource) {
        try {
            Field field = DynamicRoutingDataSource.class.getDeclaredField("dataSourceMap");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, DataSource> dataSourceMap = (Map<String, DataSource>) field.get(dynamicDataSource);

            if (dataSourceMap != null) {
                log.info("Found {} datasources in dynamic datasource", dataSourceMap.size());
                for (Map.Entry<String, DataSource> entry : dataSourceMap.entrySet()) {
                    HikariDataSource hikariDs = extractHikariDataSource(entry.getValue());
                    if (hikariDs != null) {
                        configureHikariMetrics(hikariDs, entry.getKey());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to configure dynamic datasources: {}", e.getMessage(), e);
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
                        log.debug("Found HikariDataSource in field: {}", fieldName);
                        return (HikariDataSource) value;
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }

            // Fallback: scan all fields
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(dataSource);
                    if (value instanceof HikariDataSource) {
                        log.debug("Found HikariDataSource in field: {}", field.getName());
                        return (HikariDataSource) value;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            log.debug("Failed to extract HikariDataSource: {}", e.getMessage());
        }

        return null;
    }

    private void configureHikariMetrics(HikariDataSource hikariDataSource, String poolName) {
        if (!metricsRegistered) {
            return;
        }

        try {
            // Check if already configured
            if (hikariDataSource.getMetricsTrackerFactory() != null) {
                log.debug("Pool {} already has a metrics tracker configured", poolName);
                return;
            }

            HikariPrometheusMetricsTrackerFactory trackerFactory =
                    new HikariPrometheusMetricsTrackerFactory(
                            poolName,
                            connectionCreationGlobal,
                            connectionUsageGlobal,
                            connectionAcquiredGlobal
                    );

            hikariDataSource.setMetricsTrackerFactory(trackerFactory);
            log.info("Successfully configured Prometheus metrics tracker for HikariCP pool: {}", poolName);
        } catch (Exception e) {
            log.warn("Failed to configure metrics tracker for pool {}: {}", poolName, e.getMessage(), e);
        }
    }
}

