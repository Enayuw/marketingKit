package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Link Detail Response
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Link detail response")
public class LinkDetailResponse {
    
    @Schema(description = "Link information")
    private LinkInfoVO linkInfo;
    
    @Schema(description = "Node list")
    private List<LinkNodeDetailVO> nodes;
}
