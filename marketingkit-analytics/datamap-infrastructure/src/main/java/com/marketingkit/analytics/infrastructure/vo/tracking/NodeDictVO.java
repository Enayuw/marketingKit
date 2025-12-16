package com.marketingkit.analytics.infrastructure.vo.tracking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Node Dictionary VO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Node dictionary information")
public class NodeDictVO {
    
    @Schema(description = "Node dictionary ID")
    private Long id;
    
    @Schema(description = "API code")
    private String apiCode;
    
    @Schema(description = "Node code (ClassName.methodName)")
    private String nodeCode;
    
    @Schema(description = "Node type (API/JOB/RabbitMQ/RocketMQ)")
    private String nodeType;
    
    @Schema(description = "Node name")
    private String nodeName;
    
    @Schema(description = "Node description")
    private String nodeDesc;
    
    @Schema(description = "Is active (1-yes, 0-no)")
    private Integer isActive;
    
    @Schema(description = "Create time")
    private LocalDateTime createTime;
    
    @Schema(description = "Update time")
    private LocalDateTime updateTime;
}
