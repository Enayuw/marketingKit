package com.marketingkit.analytics.infrastructure.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Link Auto Discovery Result DTO
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkAutoDiscoverResult {
    
    /**
     * Number of scanned apiCodes
     */
    private int scannedApiCodes;
    
    /**
     * Number of successful matches
     */
    private int matchedCount;
    
    /**
     * Number of generated links
     */
    private int generatedCount;
    
    /**
     * Number of skipped (duplicate) links
     */
    private int skippedCount;
    
    /**
     * Number of updated links
     */
    private int updatedCount;
    
    /**
     * Number of failed operations
     */
    private int failedCount;
    
    /**
     * Scan start time
     */
    private String scanStartTime;
    
    /**
     * Scan end time
     */
    private String scanEndTime;
}
