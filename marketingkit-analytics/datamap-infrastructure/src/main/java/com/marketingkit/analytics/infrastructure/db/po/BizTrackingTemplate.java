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
 * Link Template Main Table
 * 
 * Table: biz_tracking_template
 * Database: marketing (TiDB)
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_template")
public class BizTrackingTemplate {
    
    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * Template name
     */
    private String templateName;
    
    /**
     * Template description
     */
    private String description;
    
    /**
     * Status: 0-disabled 1-enabled
     */
    private Integer status;
    
    /**
     * Link graph structure (JSON format, including nodes, edges, positions, etc.)
     */
    private String graphJson;
    
    /**
     * Create time
     */
    private LocalDateTime createTime;
    
    /**
     * Update time
     */
    private LocalDateTime updateTime;
}
