package com.marketingkit.tracking.config;

import com.marketingkit.tracking.service.TrackingService;
import com.marketingkit.tracking.service.impl.TrackingServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto configuration for tracking service
 * Automatically registers TrackingService bean when mk-tracking is on classpath
 */
@Configuration
@ConditionalOnClass(TrackingService.class)
@EnableConfigurationProperties(TrackingProperties.class)
@ConditionalOnProperty(prefix = "marketingkit.tracking", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TrackingAutoConfiguration {
    
    private static final Logger logger = LoggerFactory.getLogger(TrackingAutoConfiguration.class);
    
    @Bean
    @ConditionalOnMissingBean
    public TrackingService trackingService() {
        logger.info("Initializing MarketingKit Tracking Service - Auto Configuration");
        return new TrackingServiceImpl();
    }
}

