package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShortLinkStatisticResultDTO {

    private Long id;
    /**
     * API code
     */
    private String apiCode;

    /**
     * Validity period (days)
     */
    private Integer validPeriodDay;

    /**
     * Transfer rule name
     */
    private String linkRuleName;

    /**
     * Source URL
     */
    private String sourceUrl;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule
     */
    private Byte longUrlType;

    /**
     * Remaining valid days
     */
    private Long remainDays;

    /**
     * Total valid visits (PV)
     */
    private Long validTotalPv;
    /**
     * Total invalid visits (PV)
     */
    private Long invalidTotalPv;
    /**
     * Total visits (PV)
     */
    private Long totalPv;

    /**
     * Total unique visitors (UV, based on IP)
     */
    private Long totalUv;

    /**
     * Today's visits (PV)
     */
    private Long todayPv;
    /**
     * Today's valid visits (PV)
     */
    private Long validTodayPv;
    /**
     * Today's invalid visits (PV)
     */
    private Long invalidTodayPv;

    /**
     * Today's unique visitors (UV, based on IP)
     */
    private Long todayUv;

    /**
     * Validity start date
     */
    private String validStartDate;
    /**
     * Validity end date
     */
    private String validEndDate;

    /**
     * Transfer code
     */
    private String linkRuleCode;

    /**
     * Deletion flag: 0 for normal, 1 for deleted
     */
    private Byte isDelete;

    /**
     * Short link domain
     */
    private String shortDomain;

    /**
     * Unique key
     */
    private String targetKey;

    /**
     * Parameter rule
     */
    private String paramRule;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

    /**
     * Operator ID
     */
    private Long optUserId;

    private String optUserName;

}
