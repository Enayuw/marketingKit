package com.marketingkit.linkgo.scheduler.job;

import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.linkvisitlog.service.IpBlacklistMonitorService;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;

/**
 * IP blacklist monitoring scheduled job
 * Periodically analyze visit logs and add IPs to blacklist that meet the following conditions:
 * 1. IPs accessing the same short link more than 15 times in one day
 * 2. IPs accessing more than 5 different phone numbers (target_key) in one day
 * 
 * Note: This job is only enabled for domestic environments (international.type=inner)
 * International environments (international.type=open) will skip this job
 * 
 * @author allen.lee
 * @date 2025/10/21
 */
@Component
@Slf4j
public class IpBlacklistMonitorJob extends AbstractSimpleElasticJob {

    private static final String TITLE = "[IpBlacklistMonitorJob]";

    @Resource
    private IpBlacklistMonitorService ipBlacklistMonitorService;
    
    @Resource
    private InternationalConfig internationalConfig;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            // Check if job is allowed to run based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("{} Skipped - Job is disabled for international environments (type=open)", TITLE);
                return;
            }
            
            log.warn("{} Scheduling started, analyzing previous day's visit data", TITLE);

            // Analyze previous day's data
            LocalDate targetDate = LocalDate.now().minusDays(1);
            int blockedCount = ipBlacklistMonitorService.monitorAndBlockAbnormalIps(targetDate);

            log.warn("{} Scheduling completed, total {} abnormal IPs processed", TITLE, blockedCount);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(
                    AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    e.getMessage(),
                    TITLE), e);
        }
    }
}

