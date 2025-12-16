package com.marketingkit.analytics.infrastructure.service.impl;

import com.marketingkit.analytics.infrastructure.db.dto.NodeDiscoveryDTO;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingNodeDictMapper;
import com.marketingkit.analytics.infrastructure.db.mapper.MkIndicatorMapper;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingNodeDict;
import com.marketingkit.analytics.infrastructure.service.NodeDiscoverResult;
import com.marketingkit.analytics.infrastructure.service.NodeDiscoverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Node Discovery Service Implementation
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Slf4j
@Service
public class NodeDiscoverServiceImpl implements NodeDiscoverService {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Resource
    private MkIndicatorMapper mkIndicatorMapper;
    
    @Resource
    private BizTrackingNodeDictMapper nodesDictMapper;
    
    @Override
    public NodeDiscoverResult execute(int scanWindowMinutes) {
        // 1. Calculate time range
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusMinutes(scanWindowMinutes);
        
        String startTimeStr = startTime.format(FORMATTER);
        String endTimeStr = endTime.format(FORMATTER);
        
        log.warn("Scan time range: {} ~ {}", startTimeStr, endTimeStr);

        // 3. Discover nodes from mk_indicator table
        List<NodeDiscoveryDTO> discoveredNodes = mkIndicatorMapper.discoverNodes(startTimeStr, endTimeStr);
        
        if (CollectionUtils.isEmpty(discoveredNodes)) {
            log.warn("No valid nodes discovered in this scan");
            return NodeDiscoverResult.builder()
                    .discoveredNodes(0)
                    .newNodes(0)
                    .updatedNodes(0)
                    .failedNodes(0)
                    .scanStartTime(startTimeStr)
                    .scanEndTime(endTimeStr)
                    .build();
        }
        
        log.warn("Discovered {} unique node combinations in this scan", discoveredNodes.size());
        
        // 4. Process discovered nodes
        int newNodeCount = 0;
        int updatedNodeCount = 0;
        int errorCount = 0;
        
        for (NodeDiscoveryDTO discoveredNode : discoveredNodes) {
            try {
                boolean isProcessed = processNode(discoveredNode);
                if (isProcessed) {
                    newNodeCount++;
                } else {
                    updatedNodeCount++;
                }
            } catch (Exception e) {
                errorCount++;
                log.error("Failed to process node: nodeCode={}, apiCode={}, nodeType={}, error={}",
                        discoveredNode.getNodeCode(),
                        discoveredNode.getApiCode(),
                        discoveredNode.getNodeType(),
                        e.getMessage(), e);
            }
        }
        
        // 5. Return result
        NodeDiscoverResult result = NodeDiscoverResult.builder()
                .discoveredNodes(discoveredNodes.size())
                .newNodes(newNodeCount)
                .updatedNodes(updatedNodeCount)
                .failedNodes(errorCount)
                .scanStartTime(startTimeStr)
                .scanEndTime(endTimeStr)
                .build();
        
        log.warn("Node discovery completed: discovered={}, new={}, updated={}, failed={}",
                discoveredNodes.size(), newNodeCount, updatedNodeCount, errorCount);
        
        return result;
    }
    
    /**
     * Process a single node
     * 
     * @param discoveredNode Discovered node
     * @return true - new node, false - updated node
     */
    private boolean processNode(NodeDiscoveryDTO discoveredNode) {
        String nodeCode = discoveredNode.getNodeCode();
        String apiCode = discoveredNode.getApiCode();
        String nodeType = discoveredNode.getNodeType();
        String remarks = discoveredNode.getRemarks();

        // Check if node already exists
        Integer exists = nodesDictMapper.checkNodeExists(nodeCode, apiCode, nodeType);
        
        if (exists != null && exists > 0) {
            // Node exists, update last seen time
            nodesDictMapper.updateLastSeenTime(nodeCode, apiCode, nodeType);
            log.warn("Updated node last seen time: nodeCode={}, apiCode={}, nodeType={}",
                    nodeCode, apiCode, nodeType);
            return false;
        } else {
             // Node not exists, insert new node
             BizTrackingNodeDict newNode = BizTrackingNodeDict.builder()
                     .apiCode(apiCode)
                     .nodeCode(nodeCode)
                     .nodeType(nodeType)
                     .nodeName(remarks)
                     .nodeDesc("Auto-discovered node")
                     .isActive(1)
                     .build();
             
             nodesDictMapper.insert(newNode);
             log.warn("Added new node: nodeCode={}, apiCode={}, nodeType={}, recordCount={}", 
                     nodeCode, apiCode, nodeType, discoveredNode.getRecordCount());
             return true;
        }
    }

}
