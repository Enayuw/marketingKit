package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Short Link Detail Data DTO
 */
@Data
public class ShortLinkDetailDataDTO {

    /**
     * Short link URL
     */
    private String shortUrl;

    /**
     * SMS template name
     */
    private String smsTemplate;

    /**
     * Phone number
     */
    private String targetKey;

    /**
     * Visit count
     */
    private Long visitCount;

    /**
     * Effective visit count
     */
    private Long effectiveVisitCount;

    /**
     * Invalid visit count
     */
    private Long invalidVisitCount;

    /**
     * Visit time
     */
    private LocalDateTime visitTime;
} 