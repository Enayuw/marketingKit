package com.marketingkit.analytics.infrastructure.service;

/**
 * Node Discovery Service Interface
 * 
 * @author Austin
 * @since 2025/10/16
 */
public interface NodeDiscoverService {
    
    /**
     * Execute node discovery
     * Scan nodes from mk_indicator table and write to node dictionary table
     * 
     * @param scanWindowMinutes Scan time window in minutes
     * @return Processing result statistics
     */
    NodeDiscoverResult execute(int scanWindowMinutes);
}
