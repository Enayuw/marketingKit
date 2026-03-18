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
 * Link Edge Association Table
 * 
 * Table: biz_tracking_link_edge
 * Database: marketing (TiDB)
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_link_edge")
public class BizTrackingLinkEdge {
    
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
     * Source node ID (associated with biz_tracking_link_node.id)
     */
    private Long fromNodeId;
    
    /**
     * Target node ID (associated with biz_tracking_link_node.id)
     */
    private Long toNodeId;
    
    /**
     * Edge type: SOLID-solid line(required) DASHED-dashed line(optional)
     */
    private String edgeType;
    
    /**
     * Edge description
     */
    private String description;
    
    /**
     * Create time
     */
    private LocalDateTime createdTime;
    
    /**
     * Update time
     */
    private LocalDateTime updatedTime;
}
