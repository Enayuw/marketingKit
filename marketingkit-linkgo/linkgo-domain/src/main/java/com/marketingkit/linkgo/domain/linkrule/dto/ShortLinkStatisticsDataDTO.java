package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Short Link Statistics Data DTO
 */
@Data
public class ShortLinkStatisticsDataDTO {

    /**
     * API Code
     */
    private String apiCode;

    /**
     * Short link rule name
     */
    private String linkRuleName;

    /**
     * SMS template name
     */
    private String smsTemplate;

    /**
     * Rule validity: 0-invalid, 1-valid
     */
    private Integer isValid;

    /**
     * Generated short link count
     */
    private Long generatedShortLinkCount;

    /**
     * Effective click user count (phone number deduplicated)
     */
    private Long effectiveClickUserCount;

    /**
     * Effective click rate (percentage)
     */
    private BigDecimal effectiveClickRate;

    /**
     * Average click count
     */
    private BigDecimal averageClickCount;

    /**
     * Creation time
     */
    private LocalDateTime createTime;
} 