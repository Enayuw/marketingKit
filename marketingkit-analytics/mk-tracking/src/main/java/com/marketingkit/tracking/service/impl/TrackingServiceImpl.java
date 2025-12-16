package com.marketingkit.tracking.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketingkit.tracking.model.indicator.*;
import com.marketingkit.tracking.util.NodeAnalysisResult;
import com.marketingkit.tracking.util.EnhancedStackAnalyzer;
import com.marketingkit.tracking.util.TrackingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.marketingkit.tracking.service.TrackingService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Default implementation of TrackingService
 * Automatically registered by TrackingAutoConfiguration
 */
public class TrackingServiceImpl implements TrackingService{
   
    private static final Logger TRACE_LOGGER = LoggerFactory.getLogger("com.marketingkit.tracking.TraceLogger");
    private static final Logger logger = LoggerFactory.getLogger(TrackingService.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    
    /**
     * Track detailed log indicator - for data collection
     * Method overload: track(dataFlow, apiCode, remarks, content, isCollect, magnitude, batchId)
     */
    public void trackDetailedLog(DataFlowDirection dataFlow, String apiCode, String remarks, 
                     String content, Boolean isCollect, Long magnitude, String batchId) {
        track(dataFlow, apiCode, remarks, content, isCollect, null, null, 
              IndicatorType.DETAILED_LOG, batchId, false, magnitude);
    }
    
    /**
     * Track detailed business indicator - for data query
     * Method overload: track(dataFlow, apiCode, remarks, dataSource, dataCondition, magnitude, batchId)
     */
    public void trackBusinessLog(DataFlowDirection dataFlow, String apiCode, String remarks,
                     String dataSource, String dataCondition, Long magnitude, String batchId) {
        track(dataFlow, apiCode, remarks, null, null, dataSource, dataCondition, 
              IndicatorType.DETAILED_BUSINESS, batchId, false, magnitude);
    }
    
    /**
     * Track point indicator - for text recording and business magnitude
     * Method overload: track(dataFlow, apiCode, remarks, magnitude, content, batchId)
     */
    public void trackPointLog(DataFlowDirection dataFlow, String apiCode, String remarks,
                     Long magnitude, String content, String batchId) {
        track(dataFlow, apiCode, remarks, content, null, null, null, 
              IndicatorType.TRACKING_POINT, batchId, false, magnitude);
    }

    /**
     * Tracking method: with batchId and debug parameter
     * 
     * @param dataFlow data flow direction
     * @param apiCode API code
     * @param remarks remarks
     * @param content log content
     * @param isCollect is batch collection
     * @param dataSource data source
     * @param dataCondition data condition
     * @param indicatorType indicator type
     * @param batchId batch ID
     * @param debug enable debug mode
     * @param magnitude business data magnitude/quantity (for TRACKING_POINT)
     */
    private void track(DataFlowDirection dataFlow, String apiCode, String remarks, String content, 
                     Boolean isCollect, String dataSource, String dataCondition, 
                     IndicatorType indicatorType, String batchId, boolean debug, Long magnitude) {
        
        try {
            // Generate unique traceId
            String traceId = TrackingContext.generateTraceId();
            
            // Analyze stack to get nodeType and nodeCode with enhanced precision
            NodeAnalysisResult analysisResult = EnhancedStackAnalyzer.analyzeNode(debug);
            String nodeType = analysisResult.getNodeType();
            String nodeCode = analysisResult.getNodeCode();
            
            if (debug) {
                logger.warn("Tracking Debug - Enhanced Analysis Result: {}", analysisResult);
                logger.warn("Tracking Debug - Performance Stats: {}", EnhancedStackAnalyzer.getPerformanceStats());
            }
            
            // Get current execution time
            String executionTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
            String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
            
            // Create indicator directly based on type
            BaseIndicator indicator;
            switch (indicatorType) {
                case DETAILED_LOG:
                    indicator = DetailedLogIndicator.builder()
                            .traceId(traceId)
                            .batchId(batchId)
                            .nodeType(nodeType)
                            .nodeCode(nodeCode)
                            .dataFlow(dataFlow.getCode())
                            .apiCode(apiCode)
                            .executionTime(executionTime)
                            .indicatorType(indicatorType.getCode())
                            .remarks(remarks)
                            .magnitude(magnitude)
                            .createTime(currentTime)
                            .updateTime(currentTime)
                            .content(content)
                            .isCollect(isCollect)
                            .build();
                    break;
                case DETAILED_BUSINESS:
                    indicator = DetailedBusinessIndicator.builder()
                            .traceId(traceId)
                            .batchId(batchId)
                            .nodeType(nodeType)
                            .nodeCode(nodeCode)
                            .dataFlow(dataFlow.getCode())
                            .apiCode(apiCode)
                            .executionTime(executionTime)
                            .indicatorType(indicatorType.getCode())
                            .remarks(remarks)
                            .magnitude(magnitude)
                            .createTime(currentTime)
                            .updateTime(currentTime)
                            .dataSource(dataSource)
                            .dataCondition(dataCondition)
                            .build();
                    break;
                case TRACKING_POINT:
                    indicator = TrackingPointIndicator.builder()
                            .traceId(traceId)
                            .batchId(batchId)
                            .nodeType(nodeType)
                            .nodeCode(nodeCode)
                            .dataFlow(dataFlow.getCode())
                            .apiCode(apiCode)
                            .executionTime(executionTime)
                            .indicatorType(IndicatorType.TRACKING_POINT.getCode())
                            .remarks(remarks)
                            .magnitude(magnitude)
                            .createTime(currentTime)
                            .updateTime(currentTime)
                            .content(content)
                            .build();
                    break;
                default:
                    // For other types, create base indicator
                    indicator = BaseIndicator.builder()
                            .traceId(traceId)
                            .batchId(batchId)
                            .nodeType(nodeType)
                            .nodeCode(nodeCode)
                            .dataFlow(dataFlow.getCode())
                            .apiCode(apiCode)
                            .executionTime(executionTime)
                            .indicatorType(indicatorType.getCode())
                            .remarks(remarks)
                            .magnitude(magnitude)
                            .createTime(currentTime)
                            .updateTime(currentTime)
                            .build();
                    break;
            }
            
            // Log the indicator
            logIndicator(indicator);
            
        } catch (Exception e) {
            logger.error("Error in tracking: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Log indicator to mc-trace-log file
     */
    private void logIndicator(BaseIndicator indicator) {
        try {
            String jsonString = objectMapper.writeValueAsString(indicator);
            TRACE_LOGGER.warn("TRACKING_INDICATOR: {}", jsonString);
        } catch (Exception e) {
            logger.error("Error serializing indicator to JSON: {}", e.getMessage(), e);
            // Fallback to simple string logging
            TRACE_LOGGER.warn("TRACKING_INDICATOR: traceId={}, batchId={}, nodeType={}, nodeCode={}, indicatorType={}",
                    indicator.getTraceId(), indicator.getBatchId(), indicator.getNodeType(), 
                    indicator.getNodeCode(), indicator.getIndicatorType());
        }
    }
}
