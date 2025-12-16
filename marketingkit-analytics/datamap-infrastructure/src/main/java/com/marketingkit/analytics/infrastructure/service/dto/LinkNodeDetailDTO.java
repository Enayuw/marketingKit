package com.marketingkit.analytics.infrastructure.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link Node Detail DTO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkNodeDetailDTO {
    
    private Long id;
    private Long linkId;
    private Long nodeId;
    private Long nodeDictId;
    private String nodeAlias;
    private Integer status;
    
    // Node dictionary info
    private String nodeCode;
    private String apiCode;
    private String nodeType;
    private String nodeName;
    
    // Statistics info
    private Long totalCount;
    private Long totalMagnitude;
    private LocalDateTime firstUpdateTime;
    private LocalDateTime lastUpdateTime;
    private Integer updateCount;
}
