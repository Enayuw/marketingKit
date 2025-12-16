package com.marketingkit.linkgo.domain.linkvisitlog.service;


import cn.hutool.json.JSONObject;
import com.marketingkit.common.model.result.Result;

public interface AccessLogService {

    Result<Boolean> handleAccessLog(String message);

    void processAbnormalAccessMessage(JSONObject message);
}
