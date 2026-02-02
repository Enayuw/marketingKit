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
 * Link Node Association Table
 * 
 * Table: biz_tracking_link_node
 * Database: marketing (TiDB)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_link_node")
public class BizTrackingLinkNode {
    
    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Link ID
     */
    private Long linkId;
    
    /**
     * Node ID
     */
    private Long nodeId;
    
    /**
     * Node dictionary ID
     */
    private Long nodeDictId;
    
    /**
     * Node alias (display name in link)
     */
    private String nodeAlias;
    
    /**
     * Edge type: SOLID/DASHED
     */
    private String edgeType;
    
    /**
     * Status (0-disabled, 1-enabled)
     */
    private Integer status;
    
    /**
     * Create time
     */
    private LocalDateTime createdTime;
    
    /**
     * Update time
     */
    private LocalDateTime updatedTime;
}
