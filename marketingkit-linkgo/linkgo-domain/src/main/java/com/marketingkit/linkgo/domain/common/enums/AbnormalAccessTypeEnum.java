package com.marketingkit.linkgo.domain.common.enums;

import lombok.Getter;

/**
 * Abnormal access type enumeration
 * 
 * @author allen.lee
 * @date 2025/9/18
 */
@Getter
public enum AbnormalAccessTypeEnum {

    /**
     * Invalid short code format
     */
    INVALID_FORMAT("INVALID_FORMAT", "Invalid short code format"),

    /**
     * Rate limit exceeded
     */
    RATE_LIMIT("RATE_LIMIT", "Access rate limit exceeded"),

    /**
     * Blacklisted access
     */
    BLACKLIST("BLACKLIST", "Blacklisted IP or User Agent access");

    AbnormalAccessTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Type code
     */
    private final String code;

    /**
     * Type description
     */
    private final String desc;
}
