package com.marketingkit.analytics.scheduler.job;

import com.marketingkit.common.utils.AlertLog;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverResult;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Link Auto Discovery Scheduled Job
 *
 * Features:
 * 1. Executes daily (configurable)
 * 2. Scans mk_indicator table data from the previous day
 * 3. Matches against configured templates (must match ALL solid nodes AND edges)
 * 4. Automatically generates or updates links with proper deduplication
 * 
 * Data Flow:
 * - Reads templates from TiDB biz_tracking_template* tables
 * - Reads indicator data from Doris mk_indicator table
 * - Writes to TiDB biz_tracking_link, biz_tracking_link_node, biz_tracking_link_edge tables
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Slf4j
@Component
public class LinkAutoDiscoverJob extends AbstractSimpleElasticJob {
    
    private static final String TITLE = "[Link Auto Discover Task]";
    
    /**
     * Scan time window (days)
     * Scans data from the previous day by default
     */
    private static final int SCAN_DAYS = 1;
    
    @Resource
    private LinkAutoDiscoverService linkAutoDiscoverService;
    
    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            log.warn(TITLE + " Link auto discovery task started");
            
            // Execute link auto discovery
            LinkAutoDiscoverResult result = linkAutoDiscoverService.execute(SCAN_DAYS);
            
            // Output statistics
            log.warn(TITLE + " Link auto discovery task completed - " +
                    "Scanned apiCodes: {}, Matched: {}, Generated: {}, Updated: {}, Skipped: {}, Failed: {}",
                    result.getScannedApiCodes(),
                    result.getMatchedCount(),
                    result.getGeneratedCount(),
                    result.getUpdatedCount(),
                    result.getSkippedCount(),
                    result.getFailedCount());
            
            // Log alarm if there are failures
            if (result.getFailedCount() > 0) {
                log.warn(AlertLog.buildWarnMessage(
                        AlarmSendCodeEnum.MARKETINGANALYTICS_SERVICEERROR.getCode(),
                        String.format("Link auto discovery task failed to process %d apiCodes", result.getFailedCount()),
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
