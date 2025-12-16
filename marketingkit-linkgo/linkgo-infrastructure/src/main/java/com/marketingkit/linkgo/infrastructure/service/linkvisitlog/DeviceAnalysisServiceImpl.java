package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.linkvisitlog.service.DeviceAnalysisService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.RiskControlService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.UserAgentParseService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.RiskAssessmentResult;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkVisitLogPO;
import com.marketingkit.linkgo.infrastructure.util.DynaExecutors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Device information analysis service implementation
 * Updates b_short_link_visit_log table with parsed browser, OS, and device info
 * Multi-threaded processing for large data volumes
 * @author allen.lee
 * @date 2025/10/21
 */
@Slf4j
@Service
public class DeviceAnalysisServiceImpl implements DeviceAnalysisService {

    @Resource
    private ShortLinkVisitLogMapper visitLogMapper;
    
    @Resource
    private UserAgentParseService userAgentParseService;
    
    @Resource
    private RiskControlService riskControlService;

    /**
     * Thread pool size (can be configured)
     */
    private static final int THREAD_POOL_SIZE = 10;

    /**
     * Batch size per thread
     */
    private static final int BATCH_SIZE = 2000;

    @Override
    public void analyzeDeviceInfo(int batchSize) {
        try {
            log.info("Starting multi-threaded device info analysis task");

            // 1. Query ID range of unanalyzed records
            Map<String, Object> idRange = visitLogMapper.selectUnanalyzedIdRange();
            if (idRange == null || idRange.get("minId") == null || idRange.get("maxId") == null) {
                log.warn("No unanalyzed records found");
                return;
            }

            Long minId = ((Number) idRange.get("minId")).longValue();
            Long maxId = ((Number) idRange.get("maxId")).longValue();
            Long totalCount = ((Number) idRange.get("totalCount")).longValue();

            log.warn("Found {} unanalyzed records, ID range: {} - {}", totalCount, minId, maxId);

            // 2. Calculate ID range segments
            List<IdRange> idRanges = calculateIdRanges(minId, maxId, BATCH_SIZE);

            // 3. Create thread pool
            ThreadPoolExecutor threadPool = DynaExecutors.getThreadPool(THREAD_POOL_SIZE, THREAD_POOL_SIZE, "deviceAnalysis", 50);
            AtomicInteger totalSuccess = new AtomicInteger(0);
            AtomicInteger totalFail = new AtomicInteger(0);

            // 4. Submit tasks for each ID range
            for (IdRange range : idRanges) {
                threadPool.submit(() -> {
                    try {
                        log.info("Thread {} processing ID range: {} - {}",
                                Thread.currentThread().getName(), range.getMinId(), range.getMaxId());

                        int[] result = processBatch(range.getMinId(), range.getMaxId(), BATCH_SIZE);
                        totalSuccess.addAndGet(result[0]);
                        totalFail.addAndGet(result[1]);

                        log.warn("Thread {} completed, success: {}, failed: {}",
                                Thread.currentThread().getName(), result[0], result[1]);
                    } catch (Exception e) {
                        log.error("Thread {} error processing ID range {} - {}: {}",
                                Thread.currentThread().getName(), range.getMinId(), range.getMaxId(), e.getMessage(), e);
                    }
                });
            }
            
            // 5. Wait for all tasks to complete
            shutdownThreadPool(threadPool);
            
            log.warn("Device info analysis task completed, total success: {}, total failed: {}", 
                    totalSuccess.get(), totalFail.get());

        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(
                    AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Device info analysis task execution failed: " + e.getMessage()), e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Enrich visit log record with parsed device information
     * Updates device fields only if they are currently null or Unknown
     */
    private void enrichRecordWithDeviceInfo(ShortLinkVisitLogPO record, DeviceInfo deviceInfo) {
        // Always update browser and OS information
        record.setBrowserName(deviceInfo.getBrowserName());
        record.setBrowserVersion(deviceInfo.getBrowserVersion());
        record.setOsName(deviceInfo.getOsName());
        record.setOsVersion(deviceInfo.getOsVersion());
        record.setDeviceType(deviceInfo.getDeviceType());
        record.setDeviceBrand(deviceInfo.getDeviceBrand());
        record.setDeviceModel(deviceInfo.getDeviceModel());
    }

    /**
     * Calculate ID range segments
     */
    private List<IdRange> calculateIdRanges(Long minId, Long maxId, int batchSize) {
        List<IdRange> ranges = new ArrayList<>();
        long currentMin = minId;
        
        while (currentMin <= maxId) {
            long currentMax = Math.min(currentMin + batchSize - 1, maxId);
            ranges.add(new IdRange(currentMin, currentMax));
            currentMin = currentMax + 1;
        }
        
        return ranges;
    }

    /**
     * Process a batch of records
     * @return int[] {successCount, failCount}
     */
    public int[] processBatch(Long minId, Long maxId, int limit) {
        int successCount = 0;
        int failCount = 0;

        try {
            // Query records by ID range
            List<ShortLinkVisitLogPO> records = visitLogMapper.selectUnanalyzedRecordsByIdRange(minId, maxId, limit);
            
            if (records == null || records.isEmpty()) {
                return new int[]{0, 0};
            }

            // Process each record
            for (ShortLinkVisitLogPO record : records) {
                try {
                    // Step 1: Parse User-Agent 
                    DeviceInfo deviceInfo = userAgentParseService.parse(record.getUaAgent());

                    // Step 2: Enrich record with parsed device information
                    enrichRecordWithDeviceInfo(record, deviceInfo);

                    // Step 3: Assess risk 
                    RiskAssessmentResult riskResult = riskControlService.assessRisk(deviceInfo);
                    record.setIsAbnormal(riskResult.isAbnormal() ? 1 : 0);
                    record.setAbnormalReason(riskResult.isAbnormal() ? riskResult.getAbnormalReason() : null);

                    // Step 4: Persist to database
                    int updateCount = visitLogMapper.updateDeviceInfo(record);
                    if (updateCount > 0) {
                        successCount++;
                    } else {
                        failCount++;
                        log.warn("Failed to update record ID: {}", record.getId());
                    }

                } catch (Exception e) {
                    failCount++;
                    log.warn("Error processing record [{}]: {}", record.getId(), e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("Error processing batch [{} - {}]: {}", minId, maxId, e.getMessage(), e);
            throw e;
        }

        return new int[]{successCount, failCount};
    }

    /**
     * ID range holder
     */
    private static class IdRange {
        private final Long minId;
        private final Long maxId;

        public IdRange(Long minId, Long maxId) {
            this.minId = minId;
            this.maxId = maxId;
        }

        public Long getMinId() {
            return minId;
        }

        public Long getMaxId() {
            return maxId;
        }
    }

    /**
     * Shutdown thread pool and wait for all tasks to complete
     */
    private void shutdownThreadPool(ThreadPoolExecutor executor) {
        executor.shutdown();
        try {
            // Wait for all tasks to complete, check every 3 seconds
            while (!executor.isTerminated()) {
                Thread.sleep(3000L);
                log.info("Waiting for tasks to complete, active: {}, completed: {}/{}", 
                        executor.getActiveCount(), 
                        executor.getCompletedTaskCount(), 
                        executor.getTaskCount());
            }
        } catch (InterruptedException e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Thread pool shutdown interrupted: " + e.getMessage()), e);
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

