package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Create Link Response
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create link response")
public class CreateLinkResponse {
    
    @Schema(description = "Link ID")
    private Long linkId;
    
    @Schema(description = "Link code")
    private String linkCode;
    
    @Schema(description = "Node count")
    private Integer nodeCount;
}
