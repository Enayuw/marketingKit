package com.marketingkit.linkgo.domain.linkrule.vo;

import lombok.Data;


/**
 * Transfer domain response
 */
@Data
public class ShortLinkDomainVO {

    private Long id;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Domain name
     */
    private String shortDomain;

    /**
     * Domain type: 1 for short link domain, 2 for transfer domain
     */
    private Byte shortDomainType;

    /**
     * Request type
     */
    private String requestType;

    /**
     * Transfer type
     */
    private String transferType;


}
