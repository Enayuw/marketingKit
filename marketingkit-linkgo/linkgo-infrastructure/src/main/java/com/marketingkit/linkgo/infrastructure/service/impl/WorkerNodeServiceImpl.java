package com.marketingkit.linkgo.infrastructure.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.WorkerNodeMapper;
import com.marketingkit.linkgo.infrastructure.db.po.WorkerNode;
import com.marketingkit.linkgo.infrastructure.service.WorkerNodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Worker Node Service Implementation Class
 */
@Slf4j
@Service
public class WorkerNodeServiceImpl implements WorkerNodeService {

    @Resource
    private WorkerNodeMapper workerNodeMapper;

    @Override
    public WorkerNode registerWorkerNode(String instanceId, long lastTimestamp) {
        // Allocate ID combination in Java code
        Map<String, Integer> workerPair = getAvailableWorkerPairInJava();
        Integer dataCenterId = null;
        Integer workerId = null;

        if (workerPair != null && !workerPair.isEmpty()) {
            dataCenterId = workerPair.get("data_center_id");
            workerId = workerPair.get("worker_id");
            log.info("Available ID combination obtained - Data Center ID: {}, Worker Machine ID: {}", dataCenterId, workerId);
        }

        if (dataCenterId == null || workerId == null) {
            return null;
        }
        // Create new node
        Date now = new Date();
        WorkerNode node = new WorkerNode()
                .setDataCenterId(dataCenterId)
                .setWorkerId(workerId)
                .setInstanceId(instanceId)
                .setIsActive(true)
                .setOnlineTime(now)
                .setLastTimestamp(lastTimestamp)
                .setCreateTime(now)
                .setUpdateTime(now);

        workerNodeMapper.insert(node);
        log.info("New worker node registered successfully: {}, Data Center ID: {}, Worker Machine ID: {}", node.getId(), dataCenterId, workerId);
        return node;
    }


    @Override
    public boolean markNodeAsOffline(Long nodeId, Long lastTimestamp) {
        // First query current node information
        WorkerNode node = workerNodeMapper.selectById(nodeId);
        if (node == null || !node.getIsActive()) {
            return false;
        }
        LambdaUpdateWrapper<WorkerNode> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(WorkerNode::getId, nodeId)
                .set(WorkerNode::getLastTimestamp, lastTimestamp)
                .set(WorkerNode::getIsActive, false)
                .set(WorkerNode::getOfflineTime, new Date())
                .set(WorkerNode::getUpdateTime, new Date());
        return workerNodeMapper.update(null, updateWrapper) > 0;
    }

    /**
     * Find available worker node ID combination in Java code
     *
     * @return Map containing data_center_id and worker_id, or null if no combination is available
     */
    private Map<String, Integer> getAvailableWorkerPairInJava() {
        // Get all allocated and active nodes
        LambdaQueryWrapper<WorkerNode> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkerNode::getIsActive, true);
        List<WorkerNode> activeNodes = workerNodeMapper.selectList(queryWrapper);

        // Create a boolean array to track used (dataCenterId, workerId) combinations
        // Array size is 32*32=1024, representing all possible combinations
        boolean[][] usedPairs = new boolean[32][32];

        // Mark used combinations
        for (WorkerNode node : activeNodes) {
            int dc = node.getDataCenterId();
            int w = node.getWorkerId();

            if (dc >= 0 && dc < 32 && w >= 0 && w < 32) {
                usedPairs[dc][w] = true;
            }
        }

        // Find the first available combination
        for (int dc = 0; dc < 32; dc++) {
            for (int w = 0; w < 32; w++) {
                if (!usedPairs[dc][w]) {
                    Map<String, Integer> result = new HashMap<>(2);
                    // Check for clock callback
                    LambdaQueryWrapper<WorkerNode> nodeLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    nodeLambdaQueryWrapper.eq(WorkerNode::getDataCenterId, dc)
                            .eq(WorkerNode::getWorkerId, w)
                            .orderByDesc(WorkerNode::getCreateTime)
                            .last("LIMIT 1");
                    WorkerNode workerNode = workerNodeMapper.selectOne(nodeLambdaQueryWrapper);

                    if (workerNode != null) {
                        // Node already exists, get the last timestamp
                        Long nodeLastTimestamp = workerNode.getLastTimestamp();
                        long currentTimestamp = System.currentTimeMillis();

                        // Check if there's a clock callback
                        if (nodeLastTimestamp != null && nodeLastTimestamp > currentTimestamp) {
                            long offset = nodeLastTimestamp - currentTimestamp;

                            if (offset > 10L) {
                                continue;
                            }
                        }
                    }
                    result.put("data_center_id", dc);
                    result.put("worker_id", w);
                    return result;
                }
            }
        }

        // If all combinations are used, return null
        return null;
    }
}