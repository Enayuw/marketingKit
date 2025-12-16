package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Short Link Statistics Request Parameters
 */
@Data
public class ShortLinkStatisticsVO {

    @Schema(description = "Short link rule codes, supports multiple selection")
    private List<String> linkRuleCodes;

    @Schema(description = "API Code list, supports multiple selection")
    private List<String> apiCodes;

    @Schema(description = "Rule creation start date")
    private String createStartDate;

    @Schema(description = "Rule creation end date")
    private String createEndDate;

    @Schema(description = "Rule validity: 0-valid (within validity period), 1-invalid (outside validity period or no validity period set), null-all")
    private Integer isValid;

    @Schema(description = "SMS template name")
    private List<String> smsTemplate;

    @Schema(description = "Current page number", defaultValue = "1")
    private Integer current = 1;

    @Schema(description = "Page size", defaultValue = "10")
    private Integer size = 10;
} 