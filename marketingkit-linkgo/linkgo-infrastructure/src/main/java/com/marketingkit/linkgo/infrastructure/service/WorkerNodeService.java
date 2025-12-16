package com.marketingkit.linkgo.infrastructure.service;

import com.marketingkit.linkgo.infrastructure.db.po.WorkerNode;

/**
 * Worker node service interface
 */
public interface WorkerNodeService {

    /**
     * Register worker node
     *
     * @param instanceId Instance ID
     * @return Registered worker node
     */
    WorkerNode registerWorkerNode(String instanceId, long lastTimestamp);



    /**
     * Mark node as offline
     *
     * @param nodeId Node ID
     * @return Whether the update was successful
     */
    boolean markNodeAsOffline(Long nodeId, Long lastTimestamp);
} 