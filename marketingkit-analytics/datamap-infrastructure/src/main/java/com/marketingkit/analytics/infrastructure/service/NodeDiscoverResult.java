package com.marketingkit.analytics.infrastructure.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Node Discovery Result
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeDiscoverResult {
    
    /**
     * Number of discovered nodes
     */
    private Integer discoveredNodes;
    
    /**
     * Number of new nodes
     */
    private Integer newNodes;
    
    /**
     * Number of updated nodes
     */
    private Integer updatedNodes;
    
    /**
     * Number of failed nodes
     */
    private Integer failedNodes;
    
    /**
     * Scan start time
     */
    private String scanStartTime;
    
    /**
     * Scan end time
     */
    private String scanEndTime;
}
