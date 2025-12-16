package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link List Item VO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link list item")
public class LinkListItemVO {
    
    @Schema(description = "Link ID")
    private Long id;
    
    @Schema(description = "Link code")
    private String linkCode;
    
    @Schema(description = "Link name")
    private String linkName;
    
    @Schema(description = "Business scene")
    private String bizScene;
    
    @Schema(description = "Link description")
    private String description;
    
    @Schema(description = "Status (0-disabled, 1-enabled)")
    private Integer status;
    
    @Schema(description = "Node count")
    private Integer nodeCount;
    
    @Schema(description = "Create time")
    private LocalDateTime createdTime;
    
    @Schema(description = "Update time")
    private LocalDateTime updatedTime;
}
