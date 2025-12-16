package com.marketingkit.linkgo.infrastructure.db.po;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 *
 * @Author: Sherlock
 * @Date: 2025-10-27
 */
@Data
public class RobotAiCallbackDataDTO {

    @JSONField(name = "url")
    private String url;

    @JSONField(name = "scene")
    private String scene;

    @JSONField(name = "msgid")
    private String msgid;

    @JSONField(name = "sign")
    private String sign;

    @JSONField(name = "record")
    private RobotAiCallbackRecord record;

}
