package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;


/**
 * Transfer rule response entity
 */
@Data
public class ShortLinkTransferRule {

    private static final long serialVersionUID = 1L;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Transfer rule name
     */
    private String linkRuleName;

    /**
     * Transfer code
     */
    private String linkRuleCode;

    /**
     * Short link domain
     */
    private String shortDomain;

    /**
     * Source URL
     */
    private String sourceUrl;

    /**
     * Validity period (days)
     */
    private Integer validPeriodDay;

    /**
     * Validity start date
     */
    private String validStartDate;

    /**
     * Validity end date
     */
    private String validEndDate;

    /**
     * Unique key
     */
    private String targetKey;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule
     */
    private Byte longUrlType;

    /**
     * Parameter rule
     */
    private String paramRule;

    /**
     * Group code in the link transfer rule group
     */
    private String ruleGroupCode;

    /**
     * Webhook enabled:0-off, 1-on, Default 0
     */
    private Byte webhookEnabled;

    /**
     * Link code length
     */
    private Integer linkCodeLength;

    /**
     * 2025/10/23 19:47
     * international dialing code+Phone Number，log encrypt
     * e.g. 8613800000000
     */
    private String phoneNumber;
}