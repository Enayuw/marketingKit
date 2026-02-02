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
 * Link Configuration Table
 * 
 * Table: biz_tracking_link
 * Database: marketing (TiDB)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_link")
public class BizTrackingLink {
    
    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Link code
     */
    private String linkCode;
    
    /**
     * Link name
     */
    private String linkName;
    
    /**
     * Business scene (collection/post-loan, etc.)
     */
    private String bizScene;
    
    /**
     * Link description
     */
    private String description;
    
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
    
    /**
     * Link graph structure (JSON format, including nodes, edges, positions, etc.)
     */
    private String graphJson;
    
    /**
     * Customer code / API code
     */
    private String apiCode;
    
    /**
     * Matched template ID
     */
    private Long templateId;
    
    /**
     * Source type: MANUAL-manual creation, AUTO-auto discovery
     */
    private String sourceType;
    
    /**
     * Auto match time
     */
    private LocalDateTime matchTime;
}
