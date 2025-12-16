package com.marketingkit.analytics.infrastructure.service.impl;

import com.marketingkit.analytics.infrastructure.db.dto.LinkNodeConfigDTO;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingLinkNodeMapper;
import com.marketingkit.analytics.infrastructure.db.mapper.MkNodeStatisticsMapper;
import com.marketingkit.analytics.infrastructure.service.RealtimeStatisticsResult;
import com.marketingkit.analytics.infrastructure.service.RealtimeStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Realtime Statistics Service Implementation
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Slf4j
@Service
public class RealtimeStatisticsServiceImpl implements RealtimeStatisticsService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Resource
    private BizTrackingLinkNodeMapper linkNodeMapper;
    
    @Resource
    private MkNodeStatisticsMapper statisticsMapper;
    
    @Override
    public RealtimeStatisticsResult execute() {
        // 1. Get statistics time range
        LocalDate today = LocalDate.now();
        String statDate = today.format(DATE_FORMATTER);
        String startTime = today.atStartOfDay().format(DATETIME_FORMATTER);
        String endTime = LocalDateTime.now().format(DATETIME_FORMATTER);
        
        log.warn("Starting realtime statistics - Date: {}, Time range: {} ~ {}", statDate, startTime, endTime);
        
        // 2. Query all enabled link node configurations
        List<LinkNodeConfigDTO> linkNodeConfigs = linkNodeMapper.selectEnabledLinkNodeConfigs();
        
        if (CollectionUtils.isEmpty(linkNodeConfigs)) {
            log.warn("No enabled link node configurations found, skipping statistics");
            return RealtimeStatisticsResult.builder()
                    .linkCount(0)
                    .nodeCount(0)
                    .successCount(0)
                    .failedCount(0)
                    .statDate(statDate)
                    .startTime(startTime)
                    .endTime(endTime)
                    .build();
        }
        
        // Count links
        long linkCount = linkNodeConfigs.stream()
                .map(LinkNodeConfigDTO::getLinkId)
                .distinct()
                .count();
        
        log.warn("Found {} enabled links, {} nodes to process", linkCount, linkNodeConfigs.size());
        
        // 3. Group by link for statistics
        Map<Long, List<LinkNodeConfigDTO>> linkNodeMap = linkNodeConfigs.stream()
                .collect(Collectors.groupingBy(LinkNodeConfigDTO::getLinkId));
        
        int successCount = 0;
        int failedCount = 0;
        
        // 4. Process nodes for each link
        for (Map.Entry<Long, List<LinkNodeConfigDTO>> entry : linkNodeMap.entrySet()) {
            Long linkId = entry.getKey();
            List<LinkNodeConfigDTO> nodes = entry.getValue();
            
            log.warn("Processing link {} - {} ({} nodes)", 
                    linkId, 
                    nodes.get(0).getLinkName(), 
                    nodes.size());
            
            for (LinkNodeConfigDTO node : nodes) {
                try {
                    // Check if statistics record exists
                    int exists = statisticsMapper.existsStatistics(
                            statDate,
                            node.getApiCode(),
                            linkId,
                            node.getLinkNodeId()
                    );
                    
                    if (exists > 0) {
                        // Record exists, perform update
                        statisticsMapper.updateFromIndicator(
                                statDate,
                                node.getApiCode(),
                                linkId,
                                node.getLinkNodeId(),
                                node.getNodeCode(),
                                startTime,
                                endTime
                        );
                    } else {
                        // Record not exists, perform insert
                        statisticsMapper.insertFromIndicator(
                                statDate,
                                node.getApiCode(),
                                linkId,
                                node.getLinkNodeId(),
                                node.getNodeCode(),
                                startTime,
                                endTime
                        );
                    }
                    successCount++;
                    
                    log.debug("Successfully processed node: linkId={}, linkNodeId={}, nodeCode={}, apiCode={}, operation={}", 
                            linkId, node.getLinkNodeId(), node.getNodeCode(), node.getApiCode(),
                            exists > 0 ? "UPDATE" : "INSERT");
                    
                } catch (Exception e) {
                    failedCount++;
                    log.error("Failed to process node: linkId={}, linkNodeId={}, nodeCode={}, apiCode={}, error={}", 
                            linkId, node.getLinkNodeId(), node.getNodeCode(), node.getApiCode(), 
                            e.getMessage(), e);
                }
            }
        }
        
        // 5. Return statistics result
        RealtimeStatisticsResult result = RealtimeStatisticsResult.builder()
                .linkCount((int) linkCount)
                .nodeCount(linkNodeConfigs.size())
                .successCount(successCount)
                .failedCount(failedCount)
                .statDate(statDate)
                .startTime(startTime)
                .endTime(endTime)
                .build();
        
        log.warn("Realtime statistics completed - Links: {}, Nodes: {}, Success: {}, Failed: {}", 
                linkCount, linkNodeConfigs.size(), successCount, failedCount);
        
        return result;
    }
}
