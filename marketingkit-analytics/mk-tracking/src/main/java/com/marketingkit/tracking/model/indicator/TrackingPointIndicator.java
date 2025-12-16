package com.marketingkit.tracking.model.indicator;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Tracking point indicator
 * Extends base indicator with tracking point specific attributes
 * Used for simple text recording and business magnitude tracking
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class TrackingPointIndicator extends BaseIndicator {
    
    /**
     * Text content for tracking point
     */
    private String content;
}
