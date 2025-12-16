package com.marketingkit.linkgo.infrastructure.db.po;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 *
 * @Author: Sherlock
 * @Date: 2025-10-27
 */
@Data
public class RobotAiCallbackRecord {

    @JSONField(name = "id")
    private Long id;
    @JSONField(name = "visit_time")
    private Long visitTime;
    @JSONField(name = "ip")
    private String ip;
    @JSONField(name = "user_agent")
    private String userAgent;
    @JSONField(name = "referer")
    private String referer;
    @JSONField(name = "target_url")
    private String targetUrl;
    @JSONField(name = "z")
    private String z;
    @JSONField(name = "new_visitor")
    private Boolean newVisitor;
    @JSONField(name = "country_code")
    private String countryCode;
    @JSONField(name = "country")
    private String country;
    @JSONField(name = "region")
    private String region;
    @JSONField(name = "city")
    private String city;
    @JSONField(name = "is_robot")
    private Boolean isRobot;
    @JSONField(name = "browser")
    private String browser;
    @JSONField(name = "os")
    private String os;
    @JSONField(name = "device")
    private String device;
    @JSONField(name = "network")
    private String network;
    @JSONField(name = "is_abnormal")
    private Integer isAbnormal;
    @JSONField(name = "abnormal_reason")
    private String abnormalReason;

}
