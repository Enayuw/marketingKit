package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Update Link Status Request
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Update link status request")
public class UpdateLinkStatusRequest {
    
    @Schema(description = "Link ID list", required = true)
    @NotEmpty(message = "Link ID list cannot be empty")
    private List<Long> ids;
    
    @Schema(description = "Status (0-disabled, 1-enabled)", required = true)
    @NotNull(message = "Status cannot be empty")
    private Integer status;
}
