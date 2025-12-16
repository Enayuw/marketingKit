package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Statistics Summary DTO
 */
@Data
public class StatisticsSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Total created count
     */
    private Long totalSentCount;
    
    /**
     * Effective visit rate (percentage)
     */
    private BigDecimal effectiveVisitRate;
    
    /**
     * Effective click user count
     */
    private Long effectiveClickUserCount;
    
    /**
     * Effective click count
     */
    private Long effectiveClickCount;
}