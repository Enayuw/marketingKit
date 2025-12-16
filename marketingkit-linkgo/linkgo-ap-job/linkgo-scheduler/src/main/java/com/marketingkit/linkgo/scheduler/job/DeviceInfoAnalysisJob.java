package com.marketingkit.linkgo.scheduler.job;

import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.linkvisitlog.service.DeviceAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Device information analysis scheduled job
 * Periodically extract data from visit log table for UA parsing and anomaly detection
 * @author allen.lee
 * @date 2025/10/21
 */
@Component
@Slf4j
public class DeviceInfoAnalysisJob extends AbstractSimpleElasticJob {

    private static final String TITLE = "[DeviceInfoAnalysisJob]";
    
    /**
     * Number of records per batch
     */
    private static final int BATCH_SIZE = 2000;

    @Resource
    private DeviceAnalysisService deviceAnalysisService;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            log.warn("{} Scheduling started, batch size: {}", TITLE, BATCH_SIZE);

            // Execute device information analysis
            deviceAnalysisService.analyzeDeviceInfo(BATCH_SIZE);

            log.warn("{} Scheduling completed", TITLE);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(
                    AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    e.getMessage(),
                    TITLE), e);
        }
    }
}

