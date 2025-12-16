package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Detail Data Summary DTO
 */
@Data
public class DetailSummaryDTO {

    /**
     * Total sent count
     */
    private Long totalSentCount;

    /**
     * Effective visit rate (percentage)
     */
    private BigDecimal effectiveVisitRate;

    /**
     * Effective click user count (deduplicated)
     */
    private Long effectiveClickUserCount;

    /**
     * Effective click count (not deduplicated)
     */
    private Long effectiveClickCount;
} 