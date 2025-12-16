package com.marketingkit.linkgo.scheduler.job;

import com.marketingkit.common.utils.AlertLog;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.linkgo.domain.visitstatistics.DailyVisitStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;

@Component
@Slf4j
public class ShortLinkDailyVisitStatisticsJob extends AbstractSimpleElasticJob {

    private final static String TITLE = "[ShortLinkDailyVisitStatisticsJob]";

    @Resource
    private DailyVisitStatisticsService statisticsService;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            log.warn(TITLE + "Scheduling started, statistics from the day before yesterday");

            String actionDate = LocalDate.now().minusDays(2).toString();
            statisticsService.action(actionDate);
            log.warn(TITLE + "Scheduling completed");
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), e.getMessage(), TITLE), e);
        }
    }
}
