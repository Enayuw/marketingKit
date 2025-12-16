package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Short Link Detail Result Data
 */
@Data
public class ShortLinkDetailResultVO {

    @Schema(description = "Short link URL")
    private String shortUrl;

    @Schema(description = "SMS template name")
    private String smsTemplate;

    @Schema(description = "Phone number")
    private String targetKey;

    @Schema(description = "Visit count")
    private Long visitCount;

    @Schema(description = "Effective visit count")
    private Long effectiveVisitCount;

    @Schema(description = "Invalid visit count")
    private Long invalidVisitCount;

    @Schema(description = "Visit time")
    private LocalDateTime visitTime;
} 