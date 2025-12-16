package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * Link Node VO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link node information")
public class LinkNodeVO {
    
    @Schema(description = "Node ID")
    private Long nodeId;
    
    @Schema(description = "Node dictionary ID", required = true)
    @NotNull(message = "Node dictionary ID cannot be empty")
    private Long nodeDictId;
    
    @Schema(description = "Node alias (display name in link)")
    private String nodeAlias;
}
