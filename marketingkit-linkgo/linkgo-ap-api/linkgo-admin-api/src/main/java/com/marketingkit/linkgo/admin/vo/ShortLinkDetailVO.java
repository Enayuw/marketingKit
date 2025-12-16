package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Short Link Detail Data Request Parameters
 */
@Data
public class ShortLinkDetailVO {

    @Schema(description = "Short link rule code")
    private String linkRuleCode;

    @Schema(description = "Time range start date")
    private String startDate;

    @Schema(description = "Time range end date")
    private String endDate;

    @Schema(description = "Visit status: 0-normal, 1-abnormal, null-all")
    private Integer visitStatus;

    @Schema(description = "SMS template name")
    private List<String> smsTemplate;

    @Schema(description = "Current page number", defaultValue = "1")
    private Integer current = 1;

    @Schema(description = "Page size", defaultValue = "10")
    private Integer size = 10;
} 