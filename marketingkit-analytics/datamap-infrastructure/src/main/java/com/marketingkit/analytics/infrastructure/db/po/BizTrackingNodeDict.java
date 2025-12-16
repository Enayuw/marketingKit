package com.marketingkit.analytics.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Tracking Node Dictionary Table
 * Stores node information auto-discovered from mk_indicator table
 * 
 * Table: biz_tracking_node_dict
 * Database: marketing (TiDB)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_node_dict")
public class BizTrackingNodeDict {
    
    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * API code
     * Maps to mk_indicator.api_code
     */
    private String apiCode;
    
    /**
     * Node code (ClassName.methodName)
     * Maps to mk_indicator.node_code
     */
    private String nodeCode;
    
    /**
     * Node type
     * API/JOB/RabbitMQ/RocketMQ
     * Maps to mk_indicator.node_type
     */
    private String nodeType;
    
    /**
     * Node name
     * Friendly display name
     */
    private String nodeName;
    
    /**
     * Node description
     */
    private String nodeDesc;
    
    /**
     * Is active
     * 1-yes, 0-no
     */
    private Integer isActive;
    
    /**
     * Create time
     */
    private LocalDateTime createTime;
    
    /**
     * Update time
     */
    private LocalDateTime updateTime;
}
