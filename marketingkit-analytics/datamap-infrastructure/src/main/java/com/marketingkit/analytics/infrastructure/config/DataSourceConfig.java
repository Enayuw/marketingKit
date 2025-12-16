package com.marketingkit.analytics.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Data Source Configuration
 * 
 * Use @DS annotation to switch data source:
 * - Method priority is higher than class priority
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Configuration
@EnableTransactionManagement
public class DataSourceConfig {
    // Configuration is automatically completed through application.yml and dynamic-datasource-spring-boot-starter
    // This class is mainly used to enable transaction management
}

