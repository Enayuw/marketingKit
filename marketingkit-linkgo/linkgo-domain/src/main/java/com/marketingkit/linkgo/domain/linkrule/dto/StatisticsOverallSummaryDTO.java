package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Statistics Overall Summary DTO
 */
@Data
public class StatisticsOverallSummaryDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Total rule count
     */
    private Long totalRuleCount;
    
    /**
     * Average effective click rate (percentage)
     */
    private BigDecimal averageEffectiveClickRate;
    
    /**
     * Total effective click user count
     */
    private Long totalEffectiveClickUserCount;
    
    /**
     * Average click count
     */
    private BigDecimal averageClickCount;
}
