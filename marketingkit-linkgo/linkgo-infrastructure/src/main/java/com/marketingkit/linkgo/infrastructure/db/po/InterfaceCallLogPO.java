package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * Interface call log entity
 * 
 * @author allen.lee
 * @date 2025/9/18
 */
@Data
@TableName("interface_call_log")
public class InterfaceCallLogPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("req_id")
    private String reqId;

    @TableField("url")
    private String url;

    @TableField("request_param")
    private String requestParam;

    @TableField("response_content")
    private String responseContent;

    @TableField("http_code")
    private Integer httpCode;

    @TableField("duration")
    private Long duration;

    @TableField("status")
    private String status;

    @TableField("retry_attempt")
    private Integer retryAttempt;

    @TableField("error_message")
    private String errorMessage;

    @TableField("extend_info")
    private String extendInfo;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField("api_code")
    private String apiCode;

    @TableField("rule_group_code")
    private String ruleGroupCode;

    @TableField("webhook_enabled")
    private Byte webhookEnabled;
}
