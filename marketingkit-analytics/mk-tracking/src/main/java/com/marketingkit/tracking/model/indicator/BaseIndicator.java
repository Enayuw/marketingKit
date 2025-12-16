package com.marketingkit.tracking.model.indicator;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Base indicator class
 * Contains common attributes for all types of indicators
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseIndicator {
    
    /**
     * Trace ID - unique identifier for each indicator
     */
    private String traceId;
    
    /**
     * Batch ID - groups multiple trace IDs by batch
     */
    private String batchId;
    
    /**
     * Node type (API, JOB, RabbitMQ, RocketMQ)
     */
    private String nodeType;
    
    /**
     * Node code - specific class name and method name
     */
    private String nodeCode;
    
    /**
     * Data flow direction (IN, OUT)
     */
    private String dataFlow;
    
    /**
     * API code - customer identifier
     */
    private String apiCode;
    
    /**
     * Execution time
     */
    private String executionTime;
    
    /**
     * Indicator type (DETAILED_LOG, DETAILED_BUSINESS, TRACKING_POINT)
     */
    private String indicatorType;
    
    /**
     * Remarks - additional information
     */
    private String remarks;
    
    /**
     * Business data magnitude/quantity (optional)
     */
    private Long magnitude;
    
    /**
     * Creation time
     */
    private String createTime;
    
    /**
     * Update time
     */
    private String updateTime;
}
