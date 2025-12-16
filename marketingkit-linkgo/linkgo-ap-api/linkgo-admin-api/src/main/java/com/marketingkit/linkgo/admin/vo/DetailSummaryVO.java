package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Detail Data Summary
 */
@Data
public class DetailSummaryVO {

    @Schema(description = "Total sent count")
    private Long totalSentCount;

    @Schema(description = "Effective visit rate (percentage)")
    private BigDecimal effectiveVisitRate;

    @Schema(description = "Effective click user count (deduplicated)")
    private Long effectiveClickUserCount;

    @Schema(description = "Effective click count (not deduplicated)")
    private Long effectiveClickCount;
} 