package com.marketingkit.linkgo.scheduler.job;

import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.callback.service.CallbackRetryDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * step callback retry scheduled task
 * It will retry a total of seven times.(0、2、8、24、64、160、384 min)
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Component
@Slf4j
public class StepCallbackRetryJob extends AbstractSimpleElasticJob {

    private final static String TITLE = "[StepCallbackRetryJob]";

    @Resource
    private CallbackRetryDomainService callbackRetryDomainService;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            int shardingTotalCount = context.getShardingTotalCount();
            List<Integer> shardingItems = context.getShardingItems();
            Result<String> result = callbackRetryDomainService.executeStepCallbackRetry(shardingTotalCount, shardingItems);

            if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                log.warn(TITLE + " task completed successfully: {}", result.getData());
            } else {
                log.warn(TITLE + " task completed with warnings: {}", result.getMessage());
            }
        } catch (Exception e) {
            log.error(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), 
                    e.getMessage(), TITLE), e);
        }
    }
}
