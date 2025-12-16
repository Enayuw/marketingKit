package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Link List Query Request
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link list query request")
public class LinkListRequest {
    
    @Schema(description = "Link code (fuzzy query)")
    private String linkCode;
    
    @Schema(description = "Link name (fuzzy query)")
    private String linkName;
    
    @Schema(description = "API code (fuzzy query)")
    private String apiCode;
    
    @Schema(description = "Status (0-disabled, 1-enabled)")
    private Integer status;
    
    @Schema(description = "Page number", example = "1")
    private Integer pageNum = 1;
    
    @Schema(description = "Page size", example = "20")
    private Integer pageSize = 20;
}
