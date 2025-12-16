package com.marketingkit.linkgo.scheduler.job;

import com.marketingkit.common.utils.AlertLog;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.linkgo.domain.callback.service.CallbackRetryDomainService;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Callback retry scheduled task
 * Execute every 5 minutes, retry failed callbacks through domain service
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Component
@Slf4j
public class CallbackRetryJob extends AbstractSimpleElasticJob {

    private final static String TITLE = "[CallbackRetryJob]";

    @Resource
    private CallbackRetryDomainService callbackRetryDomainService;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {

            Result<String> result = callbackRetryDomainService.executeCallbackRetry();
            
            if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                log.info(TITLE + " Callback retry task completed successfully: {}", result.getMessage());
            } else {
                log.warn(TITLE + " Callback retry task completed with warnings: {}", result.getMessage());
            }
                    
        } catch (Exception e) {
            log.error(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), 
                    e.getMessage(), TITLE), e);
        }
    }
}
