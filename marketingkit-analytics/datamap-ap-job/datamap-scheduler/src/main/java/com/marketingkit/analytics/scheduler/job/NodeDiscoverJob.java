package com.marketingkit.analytics.scheduler.job;

import com.marketingkit.common.utils.AlertLog;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.analytics.infrastructure.service.NodeDiscoverResult;
import com.marketingkit.analytics.infrastructure.service.NodeDiscoverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Node Discovery Scheduled Job
 * 
 * Features:
 * 1. Executes every 10 minutes
 * 2. Scans mk_indicator table data from the last 10 minutes
 * 3. Extracts new (node_code, api_code, node_type) combinations
 * 4. Automatically inserts into biz_tracking_node_dict node dictionary table
 * 
 * Data Flow:
 * - Reads data from Doris mk_indicator table
 * - Writes to TiDB biz_tracking_node_dict table
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Slf4j
@Component
public class NodeDiscoverJob extends AbstractSimpleElasticJob {
    
    private static final String TITLE = "[Sync Node Dictionary Task]";
    
    /**
     * Scan time window (minutes)
     * Scans data from the last 10 minutes each time
     */
    private static final int SCAN_WINDOW_MINUTES = 10;
    
    @Resource
    private NodeDiscoverService nodeDiscoverService;
    
    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            log.warn(TITLE + " Node discovery task started");
            // Execute node discovery
            NodeDiscoverResult result = nodeDiscoverService.execute(SCAN_WINDOW_MINUTES);
            
            // Output statistics
            log.warn(TITLE + " Node discovery task completed - Discovered: {}, New: {}, Updated: {}, Failed: {}",
                    result.getDiscoveredNodes(),
                    result.getNewNodes(),
                    result.getUpdatedNodes(),
                    result.getFailedNodes());
            
            // Log alarm if there are failed nodes
            if (result.getFailedNodes() > 0) {
                log.warn(AlertLog.buildWarnMessage(
                        AlarmSendCodeEnum.MARKETINGANALYTICS_SERVICEERROR.getCode(),
                        String.format("Node discovery task failed to process %d nodes", result.getFailedNodes()),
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

