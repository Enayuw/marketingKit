package com.marketingkit.analytics.infrastructure.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Realtime Statistics Result
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealtimeStatisticsResult {
    
    /**
     * Number of links processed
     */
    private Integer linkCount;
    
    /**
     * Number of nodes processed
     */
    private Integer nodeCount;
    
    /**
     * Number of successfully processed nodes
     */
    private Integer successCount;
    
    /**
     * Number of failed nodes
     */
    private Integer failedCount;
    
    /**
     * Statistics date
     */
    private String statDate;
    
    /**
     * Statistics start time
     */
    private String startTime;
    
    /**
     * Statistics end time
     */
    private String endTime;
}
