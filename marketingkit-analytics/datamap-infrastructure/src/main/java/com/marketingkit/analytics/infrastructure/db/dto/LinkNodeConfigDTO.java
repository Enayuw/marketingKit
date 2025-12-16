package com.marketingkit.analytics.infrastructure.db.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Link Node Configuration DTO
 * Contains complete information of link, link node, and node dictionary
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkNodeConfigDTO {
    
    /**
     * Link ID
     */
    private Long linkId;
    
    /**
     * Link code
     */
    private String linkCode;
    
    /**
     * Link name
     */
    private String linkName;
    
    /**
     * Business scene
     */
    private String bizScene;
    
    /**
     * Link node ID
     */
    private Long linkNodeId;
    
    /**
     * Node alias
     */
    private String nodeAlias;
    
    /**
     * Node dictionary ID
     */
    private Long nodeDictId;
    
    /**
     * API code
     */
    private String apiCode;
    
    /**
     * Node code
     */
    private String nodeCode;
    
    /**
     * Node type
     */
    private String nodeType;
    
    /**
     * Node name
     */
    private String nodeName;
}
