package com.marketingkit.analytics.scheduler.job;

import com.marketingkit.common.utils.AlertLog;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.analytics.infrastructure.service.RealtimeStatisticsResult;
import com.marketingkit.analytics.infrastructure.service.RealtimeStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Real-time Statistics Scheduled Job
 * 
 * Features:
 * 1. Executes every 10 minutes
 * 2. Reads all enabled link and node configurations
 * 3. Queries mk_indicator table data from 00:00 today to current time
 * 4. Deduplicates and aggregates by node_code + api_code + execution_time
 * 5. Calculates call count, earliest access time, latest access time, magnitude and other metrics
 * 6. UPSERT into mk_node_statistics table (stored by day dimension)
 * 
 * Data Flow:
 * - Reads link configuration from TiDB (biz_tracking_link, biz_tracking_link_node)
 * - Reads metric data from Doris (mk_indicator)
 * - Writes to Doris statistics table (mk_node_statistics)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Slf4j
@Component
public class RealtimeStatisticsJob extends AbstractSimpleElasticJob {
    
    private static final String TITLE = "[Real-time Statistics Task]";
    
    @Resource
    private RealtimeStatisticsService realtimeStatisticsService;
    
    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            log.warn(TITLE + " Real-time statistics task started");
            
            // Execute real-time statistics
            RealtimeStatisticsResult result = realtimeStatisticsService.execute();
            
            // Output statistics
            log.warn(TITLE + " Real-time statistics task completed - Date: {}, Links: {}, Nodes: {}, Success: {}, Failed: {}",
                    result.getStatDate(),
                    result.getLinkCount(),
                    result.getNodeCount(),
                    result.getSuccessCount(),
                    result.getFailedCount());
            
            // Log alarm if there are failed nodes
            if (result.getFailedCount() > 0) {
                log.warn(AlertLog.buildWarnMessage(
                        AlarmSendCodeEnum.MARKETINGANALYTICS_SERVICEERROR.getCode(),
                        String.format("Real-time statistics task failed to process %d nodes", result.getFailedCount()),
                        TITLE));
            }
            
        } catch (Exception e) {
            log.error(AlertLog.buildWarnMessage(
                    AlarmSendCodeEnum.MARKETINGANALYTICS_SERVICEERROR.getCode(),
                    e.getMessage(),
                    TITLE), e);
        }
    }
}


