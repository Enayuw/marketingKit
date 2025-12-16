package com.marketingkit.linkgo.domain.linkrule.vo;

import lombok.Data;

import java.time.LocalDateTime;


/**
 * Transfer domain response
 */
@Data
public class ShortLinkRuleDomainVO {
    /**
     * Primary key ID
     */
    private Long id;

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
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

}
