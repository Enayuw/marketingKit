package com.marketingkit.linkgo.admin.vo;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Transfer rule request parameters
 */
@Data
public class ShortLinkTransferRuleVO {

    @Schema(description = "id")
    private Long id;

    /**
     * API code
     */
    @Schema(name = "api_code")
    private String apiCode;

    /**
     * Short link domain
     */
    @Schema(description = "Short link domain")
    private String shortDomain;

    /**
     * Source URL
     */
    @Schema(description = "Long URL domain")
    private String sourceUrl;

    /**
     * Validity period (days)
     */
    @Schema(description = "Validity period (days)")
    private Integer validPeriodDay;

    /**
     * Validity start date
     */
    @Schema(description = "Validity start date")
    private String validStartDate;

    /**
     * Validity end date
     */
    @Schema(description = "Validity end date")
    private String validEndDate;

    /**
     * Unique key
     */
    @Schema(description = "Unique key")
    private String targetKey;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule
     */
    @Schema(description = "Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule")
    private Byte longUrlType;

    /**
     * Parameter rule
     */
    @Schema(description = "Parameter rule")
    private String paramRule;

    /**
     * Transfer rule name
     */
    @Schema(description = "Transfer rule name")
    private String linkRuleName;


}
