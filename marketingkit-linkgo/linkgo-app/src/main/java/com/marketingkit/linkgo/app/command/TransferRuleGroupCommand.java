package com.marketingkit.linkgo.app.command;

import lombok.Data;

/**
 * @author Hua Qiang
 * @date 2025/10/28 10:53
 */
@Data
public class TransferRuleGroupCommand {

    /**
     * Group ID
     */
    private String groupName;

    /**
     * Target URL to redirect to
     */
    private String sourceUrl;

    /**
     * Validity period in days
     */
    private Integer validPeriodDay;

    /**
     * Validity start date, format: yyyy-MM-dd
     */
    private String validStartDate;

    /**
     * Unique identifier key
     */
    private String targetKey;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule, 3: dynamic long URL rule (no concatenation)
     */
    private Byte longUrlType;

    /**
     * Parameter rule
     */
    private String paramRule;

    /**
     * System type: IN = internal, EX = external
     */
    private String sysType;

    /**
     * Short domain name
     */
    private String shortDomain;

    public TransferRuleGroupCommand(String groupName, String sourceUrl, Integer validPeriodDay, String validStartDate
            , String targetKey, Byte longUrlType, String paramRule, String sysType, String shortDomain) {
        this.groupName = groupName;
        this.sourceUrl = sourceUrl;
        this.validPeriodDay = validPeriodDay;
        this.validStartDate = validStartDate;
        this.targetKey = targetKey;
        this.longUrlType = longUrlType;
        this.paramRule = paramRule;
        this.sysType = sysType;
        this.shortDomain = shortDomain;

    }
}
