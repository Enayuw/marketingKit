package com.marketingkit.linkgo.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Data source configuration
 * 
 * Use @DS annotation to switch data source:
 * - Method priority is higher than class priority
 */
@Configuration
@EnableTransactionManagement
public class DataSourceConfig {
    // Configuration is automatically completed through application.yml and dynamic-datasource-spring-boot-starter
    // This class is mainly used to enable transaction management
} 