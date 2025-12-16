package com.marketingkit.tracking.model.indicator;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Detailed business indicator
 * Extends base indicator with business-specific attributes
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class DetailedBusinessIndicator extends BaseIndicator {
    
    /**
     * Data source
     */
    private String dataSource;
    
    /**
     * Data condition
     */
    private String dataCondition;
}