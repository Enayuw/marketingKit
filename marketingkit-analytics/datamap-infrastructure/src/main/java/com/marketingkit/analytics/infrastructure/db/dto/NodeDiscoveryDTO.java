package com.marketingkit.analytics.infrastructure.db.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Node Discovery DTO
 * Used for querying node information from mk_indicator table
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeDiscoveryDTO {
    
    /**
     * Node code (class name.method name)
     */
    private String nodeCode;
    
    /**
     * API code
     */
    private String apiCode;
    
    /**
     * Node type (API, JOB, RabbitMQ, RocketMQ)
     */
    private String nodeType;
    
    /**
     * Total record count
     */
    private Long recordCount;

    /**
     * Remarks
     */
    private String remarks;
}
