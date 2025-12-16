package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShortLinkVisitResultDTO {

    /**
     * Unique identifier value
     */
    private String targetKey;

    /**
     * Unique identifier value MD5
     */
    private String targetKeyMd5;

    /**
     * Unique identifier value SHA256
     */
    private String targetKeySha256;

    /**
     * SMS template name
     */
    private String smsTemplate;

    /**
     * Short link URL
     */
    private String shortUrl;

    /**
     * Visit time
     */
    private LocalDateTime visitTime;

    /**
     * Visitor IP
     */
    private String ip;

    /**
     * Valid flag (0-normal, 1-invalid)
     */
    private Integer status;

    /**
     * Visit count
     */
    private Integer visitNum;

    /**
     * targetUrl
     */
    private String targetUrl;


}
