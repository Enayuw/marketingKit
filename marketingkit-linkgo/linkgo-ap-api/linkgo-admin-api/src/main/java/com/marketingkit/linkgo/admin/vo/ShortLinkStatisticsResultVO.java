package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Short Link Statistics Result Data
 */
@Data
public class ShortLinkStatisticsResultVO {

    @Schema(description = "API Code")
    private String apiCode;

    @Schema(description = "Short link rule name")
    private String linkRuleName;

    @Schema(description = "SMS template name")
    private String smsTemplate;

    @Schema(description = "Rule validity: 0-invalid, 1-valid")
    private Integer isValid;

    @Schema(description = "Generated short link count")
    private Long generatedShortLinkCount;

    @Schema(description = "Effective click user count (phone number deduplicated)")
    private Long effectiveClickUserCount;

    @Schema(description = "Effective click rate (percentage)")
    private BigDecimal effectiveClickRate;

    @Schema(description = "Average click count")
    private BigDecimal averageClickCount;

    @Schema(description = "Creation time")
    private LocalDateTime createTime;
} 