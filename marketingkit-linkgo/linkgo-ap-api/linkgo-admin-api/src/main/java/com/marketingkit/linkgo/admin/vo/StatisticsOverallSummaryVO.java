package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Statistics Overall Summary VO
 */
@Data
public class StatisticsOverallSummaryVO {

    @Schema(description = "Total rule count")
    private Long totalRuleCount;

    @Schema(description = "Average effective click rate (percentage)")
    private BigDecimal averageEffectiveClickRate;

    @Schema(description = "Total effective click user count")
    private Long totalEffectiveClickUserCount;

    @Schema(description = "Average click count")
    private BigDecimal averageClickCount;
}
