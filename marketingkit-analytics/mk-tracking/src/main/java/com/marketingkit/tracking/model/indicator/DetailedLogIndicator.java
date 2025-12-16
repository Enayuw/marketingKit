package com.marketingkit.tracking.model.indicator;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Detailed log indicator
 * Extends base indicator with log-specific attributes
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class DetailedLogIndicator extends BaseIndicator {
    
    /**
     * Log content
     */
    private String content;
    
    /**
     * Is collect (single or batch)
     */
    private Boolean isCollect;
}