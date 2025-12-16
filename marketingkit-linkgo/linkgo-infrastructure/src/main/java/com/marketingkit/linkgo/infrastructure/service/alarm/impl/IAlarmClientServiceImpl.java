package com.marketingkit.linkgo.infrastructure.service.alarm.impl;

import ch.qos.logback.classic.spi.ThrowableProxy;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.common.utils.IpUtil;
import com.marketingkit.linkgo.domain.service.alarm.IAlarmService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

/**
 * Email sending client
 * @author 10400
 * @create 2017-06-27 13:33
 */
@Service
public class IAlarmClientServiceImpl implements IAlarmService, ApplicationContextAware {
    @Value("${otherConfig.alarm.secretKey:00}")
    private String secretKey;


    private static ApplicationContext context = null;
    private static final Logger log = LoggerFactory.getLogger(IAlarmClientServiceImpl.class);


    private static String PROD="prod";
    private static String PRE="pre";
    private static String DEV="dev";

    /**
     * Send email
     * @param content
     * @param title
     * @param exceptionCode
     */
    @Override
    public void sendAlarm(String content, String title, String exceptionCode){
        String activeEnv=getActiveProfile();
        String enviroment ="";
        if(DEV.equals(activeEnv) || PRE.equals(activeEnv)){
            enviroment= "Staging";
        }else if(PROD.equals(activeEnv)){
            enviroment= "Production";
        }
        String hostName = IpUtil.getHostName();
        if(StringUtils.isNotEmpty(title)){
            title="["+enviroment+"]"+hostName +title;
        }else{
            title ="["+enviroment+"]"+hostName+ JSONObject.parseObject(content).getString("serverName");
        }
        try{
            String msg = AlertLog.buildWarnMessage(exceptionCode, content, title);
            log.warn(msg);
        }catch (Exception e){
            log.error("Email sending exception", e);
        }

    }



    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /// Get current environment
    public static String getActiveProfile() {
        return context.getEnvironment().getActiveProfiles()[0];
    }

}
