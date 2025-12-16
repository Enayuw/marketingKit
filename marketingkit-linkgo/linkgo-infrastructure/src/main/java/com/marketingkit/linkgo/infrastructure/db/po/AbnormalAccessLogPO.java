package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Abnormal access log entity
 * 
 * @author allen.lee
 * @date 2025/9/18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("abnormal_access_log")
public class AbnormalAccessLogPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("req_id")
    private String reqId;

    @TableField("ip")
    private String ip;

    @TableField("ua_agent")
    private String uaAgent;

    @TableField("short_code")
    private String shortCode;

    @TableField("request_url")
    private String requestUrl;

    @TableField("http_method")
    private String httpMethod;

    @TableField("referer")
    private String referer;

    @TableField("access_type")
    private String accessType;

    @TableField("failure_cause")
    private String failureCause;

    @TableField("http_status_code")
    private Integer httpStatusCode;

    @TableField("processing_time")
    private Long processingTime;

    @TableField("visit_time")
    private LocalDateTime visitTime;

    @TableField("create_time")
    private LocalDateTime createTime;
}
