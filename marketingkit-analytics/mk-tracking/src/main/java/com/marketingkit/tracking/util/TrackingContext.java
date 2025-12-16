package com.marketingkit.tracking.util;

import java.util.UUID;

/**
 * Tracking context utility class
 * Provides ID generation utilities for tracking
 */
public class TrackingContext {
    
    /**
     * Generate a unique batch ID
     * 
     * @return generated batch ID
     */
    public static String generateBatchId() {
        return "BATCH_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    /**
     * Generate a unique trace ID
     * 
     * @return generated trace ID
     */
    public static String generateTraceId() {
        return "TRACE_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }
}
