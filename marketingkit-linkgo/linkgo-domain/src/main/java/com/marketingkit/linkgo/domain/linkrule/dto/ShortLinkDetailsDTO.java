package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

/**
 * packageName com.marketingkit.linkgo.domain.linkrule.dto
 *
 * @author allen.lee
 * @className ShortLinkDetailsDTO
 * @date 2025/4/18
 * @description TODO
 */
@Data
public class ShortLinkDetailsDTO {

    /**
     * Transfer code
     */
    private String linkRuleCode;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Short link URL
     */
    private String shortUrl;

    /**
     * Target URL
     */
    private String targetUrl;

    /**
     * Domain name
     */
    private String shortDomain;

    /**
     * MD5 unique identifier value
     */
    private String targetKeyMd5;

    /**
     * SHA256 unique identifier value
     */
    private String targetKeySha256;

    /**
     * Unique identifier value
     */
    private String targetKey;

    /**
     * Valid start date
     */
    private String validStartDate;

    /**
     * Valid end date
     */
    private String validEndDate;

    /**
     * Dynamic parameters
     */
    private String linkParams;

}
