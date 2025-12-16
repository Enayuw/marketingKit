package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Create Link Request
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Create link request")
public class CreateLinkRequest {
    
    @Schema(description = "Link name", required = true)
    @NotBlank(message = "Link name cannot be empty")
    private String linkName;
    
    @Schema(description = "Business scene", required = true)
    @NotBlank(message = "Business scene cannot be empty")
    private String bizScene;
    
    @Schema(description = "Link description")
    private String description;
    
    @Schema(description = "Node list", required = true)
    @NotEmpty(message = "Node list cannot be empty")
    @Valid
    private List<LinkNodeVO> nodes;
}
