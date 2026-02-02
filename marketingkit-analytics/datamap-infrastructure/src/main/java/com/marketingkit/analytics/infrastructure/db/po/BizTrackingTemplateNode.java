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
 * Link Template Node Table
 * 
 * Table: biz_tracking_template_node
 * Database: marketing (TiDB)
 * 
 * Note: Template is at global level, node dictionary is at apiCode level.
 * When matching, use apiCode + nodeCode + nodeType to find nodeDictId.
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("biz_tracking_template_node")
public class BizTrackingTemplateNode {
    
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
     * Node code (ClassName.methodName)
     */
    private String nodeCode;
    
    /**
     * Node type (API/JOB/RabbitMQ/RocketMQ)
     */
    private String nodeType;
    
    /**
     * Node name
     */
    private String nodeName;
    
    /**
     * Create time
     */
    private LocalDateTime createTime;
    
    /**
     * Update time
     */
    private LocalDateTime updateTime;
}
