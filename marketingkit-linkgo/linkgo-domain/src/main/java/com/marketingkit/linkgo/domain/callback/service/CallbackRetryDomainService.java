package com.marketingkit.linkgo.domain.callback.service;

import com.marketingkit.common.model.result.Result;

import java.util.List;

/**
 * Callback retry domain service
 * Handles callback retry logic according to DDD principles
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
public interface CallbackRetryDomainService {

    /**
     * Execute callback retry process
     * Find failed callbacks and retry them with max 3 attempts
     * 
     * @return retry execution result
     */
    Result<String> executeCallbackRetry();

    /**
     * Execute step callback retry process
     * Find failed callbacks and retry them with max 3 attempts
     * @Author Sherlock
     * @Date 2025/11/3 20:10
     * @param shardingTotalCount job sharding count
     * @param shardingItems job sharding items
     * @return Result<String> retry execution result
     */
    Result<String> executeStepCallbackRetry(int shardingTotalCount, List<Integer> shardingItems);


}
