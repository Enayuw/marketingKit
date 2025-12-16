package com.marketingkit.linkgo.domain.linkrulegroup.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * Short link transfer rule group
 * </p>
 *
 * @author DEFAULT
 * @since 2025-10-23
 */
@Data
public class ShortLinkTransferRuleGroup  {
    /**
     * Primary key ID
     */
    private Long id;

    /**
     * Group name
     */
    private String groupName;

    /**
     * Group ID
     */
    private String groupCode;

    /**
     * Short domain name
     */
    private String shortDomain;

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
     * Deleted flag: 0 = normal, 1 = deleted
     */
    private Byte isDelete;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;
}
