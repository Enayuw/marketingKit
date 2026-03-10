package com.marketingkit.linkgo.scheduler.controller;

import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.common.utils.AlertLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * test sre alarm code
 * @Author: Sherlock
 * @Date: 2025-12-18
 */
@Slf4j
@RestController
@RequestMapping("/test/alarm")
public class TestSreAlarm {

    @GetMapping("/generalLevel")
    public String generalLevel(Boolean flag, String code){
        try {
            log.debug("test debug generalLevel");
            log.info("test info generalLevel");
            Long a = 0L;
            Long c = a/0;
        }catch (Exception e){
            if(flag || "64000".equals(code)){
                log.warn(AlertLog.buildErrorMessage(AlarmSendCodeEnum.INTERFACE_ERROR.getCode(),
                        e.getMessage(), "test_generalLevel_64000"), e);
                log.warn(AlertLog.buildFatalMessage(AlarmSendCodeEnum.INTERFACE_ERROR.getCode(),
                        e.getMessage(), "test_generalLevel_64000"), e);
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.INTERFACE_ERROR.getCode(),
                        e.getMessage(), "test_generalLevel_64000"), e);
            }
            if(flag || "76000".equals(code)){
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.ROCKETMQ_CONSUMER_ERROR.getCode(),
                        e.getMessage(), "test_generalLevel_76000"), e);
            }
            if(flag || "6029001".equals(code)){
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.BAOXIAN_SERVICEERROR.getCode(),
                        e.getMessage(), "test_generalLevel_6029001"), e);
            }
            if(flag || "6044001".equals(code)){
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                        e.getMessage(), "test_generalLevel_6044001"), e);
            }
            if(flag || "6044002".equals(code)){
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_INTERFACEERROR.getCode(),
                        e.getMessage(), "test_generalLevel_6044002"), e);
            }
            if(flag || "6045001".equals(code)){
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.MARKETINGANALYTICS_SERVICEERROR.getCode(),
                        e.getMessage(), "test_generalLevel_6045001"), e);
            }
        }
        return "success";
    }

    @GetMapping("/seriousLevel")
    public String seriousLevel(Boolean flag, String code){
        try {
            log.debug("test debug seriousLevel");
            log.info("test info seriousLevel");
            Long a = 0L;
            Long c = a/0;
        }catch (Exception e){
            if(flag || "500000".equals(code)){
                log.warn(AlertLog.buildErrorMessage(ServiceResultEnum.UNKNOWN_ERROR.getCode(),
                        e.getMessage(), "test_seriousLevel_500000"), e);
                log.warn(AlertLog.buildFatalMessage(ServiceResultEnum.UNKNOWN_ERROR.getCode(),
                        e.getMessage(), "test_seriousLevel_500000"), e);
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.UNKNOWN_ERROR.getCode(),
                        e.getMessage(), "test_seriousLevel_500000"), e);
            }
            if(flag || "500001".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.PARAM_ERROR.getCode(),
                        e.getMessage(), "test_seriousLevel_500001"), e);
            }
            if(flag || "500002".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.BUSINESS_ERROR.getCode(),
                        e.getMessage(), "test_seriousLevel_500002"), e);
            }
            if(flag || "500003".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.NO_GROUP_RESOURCE_CREATED.getCode(),
                        e.getMessage(), "test_seriousLevel_500003"), e);
            }
            if(flag || "500004".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.NO_RESOURCES_ALLOCATED.getCode(),
                        e.getMessage(), "test_seriousLevel_500004"), e);
            }
            if(flag || "500005".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.NOT_VALID_PERIOD.getCode(),
                        e.getMessage(), "test_seriousLevel_500005"), e);
            }
            if(flag || "500006".equals(code)){
                log.warn(AlertLog.buildWarnMessage(ServiceResultEnum.NO_DOMAIN_CONFIG.getCode(),
                        e.getMessage(), "test_seriousLevel_500006"), e);
            }
            if(flag || "60000".equals(code)){
                log.error("1use default 60000 code", e);
                log.error("2use_default_60000_code", e);
            }
        }
        return "success";
    }

    @GetMapping("/urgentLevel")
    public String urgentLevel(){
        return "success";
    }

}