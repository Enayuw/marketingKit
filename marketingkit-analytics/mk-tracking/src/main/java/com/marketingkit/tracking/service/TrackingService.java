package com.marketingkit.tracking.service;

import com.marketingkit.tracking.model.indicator.*;

/**
 * Tracking service for data collection and logging
 * Implements tracking methods with method overloading
 */

public interface TrackingService {
    
    /**
     * Track detailed log indicator - for data collection
     * Method overload: track(dataFlow, apiCode, remarks, content, isCollect, magnitude, batchId)
     * 
     * @param dataFlow data flow direction
     * @param apiCode API code
     * @param remarks remarks
     * @param content log content
     * @param isCollect is batch collection
     * @param magnitude business data magnitude/quantity (optional)
     * @param batchId batch ID
     */
    public void trackDetailedLog(DataFlowDirection dataFlow, String apiCode, String remarks, 
                     String content, Boolean isCollect, Long magnitude, String batchId);
    
    /**
     * Track detailed business indicator - for data query
     * Method overload: track(dataFlow, apiCode, remarks, dataSource, dataCondition, magnitude, batchId)
     * 
     * @param dataFlow data flow direction
     * @param apiCode API code
     * @param remarks remarks
     * @param dataSource data source
     * @param dataCondition data condition
     * @param magnitude business data magnitude/quantity (optional)
     * @param batchId batch ID
     */
    public void trackBusinessLog(DataFlowDirection dataFlow, String apiCode, String remarks,
                     String dataSource, String dataCondition, Long magnitude, String batchId);
    
    /**
     * Track point indicator - for text recording and business magnitude
     * Method overload: track(dataFlow, apiCode, remarks, magnitude, content, batchId)
     * 
     * @param dataFlow data flow direction
     * @param apiCode API code
     * @param remarks remarks
     * @param magnitude business data magnitude/quantity
     * @param content text content
     * @param batchId batch ID
     */
    public void trackPointLog(DataFlowDirection dataFlow, String apiCode, String remarks,
                     Long magnitude, String content, String batchId);
}