package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link Node Detail VO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link node detail")
public class LinkNodeDetailVO {
    
    @Schema(description = "ID of link_node table")
    private Long id;
    
    @Schema(description = "Link ID")
    private Long linkId;
    
    @Schema(description = "Node ID")
    private Long nodeId;
    
    @Schema(description = "Node dictionary ID")
    private Long nodeDictId;
    
    @Schema(description = "Node alias")
    private String nodeAlias;
    
    @Schema(description = "Status (0-disabled, 1-enabled)")
    private Integer status;
    
    @Schema(description = "Total call count")
    private Long totalCount;
    
    @Schema(description = "Total data magnitude")
    private Long totalMagnitude;
    
    @Schema(description = "First update time")
    private LocalDateTime firstUpdateTime;
    
    @Schema(description = "Last update time")
    private LocalDateTime lastUpdateTime;
    
    @Schema(description = "Update count")
    private Integer updateCount;
    
    @Schema(description = "Node code")
    private String nodeCode;
    
    @Schema(description = "API code")
    private String apiCode;
    
    @Schema(description = "Node type")
    private String nodeType;
    
    @Schema(description = "Node name")
    private String nodeName;
}
