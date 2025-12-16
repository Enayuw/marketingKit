package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link Info VO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link information")
public class LinkInfoVO {
    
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
    
    @Schema(description = "Create time")
    private LocalDateTime createdTime;
    
    @Schema(description = "Update time")
    private LocalDateTime updatedTime;
}
