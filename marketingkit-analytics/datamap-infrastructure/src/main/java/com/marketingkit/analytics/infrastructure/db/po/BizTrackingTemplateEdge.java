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
 * Link Template Edge Table
 * 
 * Table: biz_tracking_template_edge
 * Database: marketing (TiDB)
 * 
 * Uses from_node_id and to_node_id to identify edge relationships, supports one-to-many
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_template_edge")
public class BizTrackingTemplateEdge {
    
    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Template ID
     */
    private Long templateId;
    
    /**
     * Source node ID (associated with biz_tracking_template_node.id)
     */
    private Long fromNodeId;
    
    /**
     * Target node ID (associated with biz_tracking_template_node.id)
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
    private LocalDateTime createTime;
    
    /**
     * Update time
     */
    private LocalDateTime updateTime;
}
