package com.marketingkit.analytics.infrastructure.service;

/**
 * Realtime Statistics Service Interface
 * 
 * @author Austin
 * @since 2025/10/16
 */
public interface RealtimeStatisticsService {
    
    /**
     * Execute realtime statistics
     * Collect statistics from 00:00 today to current time
     * 
     * @return Statistics result
     */
    RealtimeStatisticsResult execute();
}
