package com.marketingkit.linkgo.domain.linkvisitlog.service;

/**
 * Device information analysis service
 * @author allen.lee
 * @date 2025/10/21
 */
public interface DeviceAnalysisService {

    /**
     * Execute device information analysis task
     * Extract data from visit logs, parse UA, identify anomalies, and update analysis results
     * @param batchSize Batch processing size
     */
    void analyzeDeviceInfo(int batchSize);
}

