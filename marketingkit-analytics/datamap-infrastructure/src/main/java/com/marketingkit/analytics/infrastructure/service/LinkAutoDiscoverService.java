package com.marketingkit.analytics.infrastructure.service;

/**
 * Link Auto Discovery Service Interface
 * 
 * @author Austin
 * @since 2026/1/26
 */
public interface LinkAutoDiscoverService {
    
    /**
     * Execute link auto discovery
     * 
     * @param scanDays number of days to scan backward
     * @return discovery result
     */
    LinkAutoDiscoverResult execute(int scanDays);
}
