package com.marketingkit.linkgo.domain.linkrule.enums;

import lombok.Getter;

/**
 * Link length type enumeration
 * Used to determine link length configuration and callback requirements
 * 
 * @author allen.lee
 * @date 2025/9/16
 */
@Getter
public enum LinkLengthTypeEnum {

    /**
     * Standard short link (default length, 7 characters)
     * No special callback configuration required
     */
    STANDARD("standard", "Standard short link", 7, false),
    
    /**
     * Long short link (10 characters)
     * May require special callback configuration
     */
    LONG("long", "Long short link", 10, true);

    LinkLengthTypeEnum(String type, String desc, int length, boolean needCallback) {
        this.type = type;
        this.desc = desc;
        this.length = length;
        this.needCallback = needCallback;
    }

    /**
     * Link type identifier
     */
    private String type;

    /**
     * Description
     */
    private String desc;

    /**
     * Link length
     */
    private int length;

    /**
     * Whether callback configuration is needed
     */
    private boolean needCallback;

    /**
     * Get enum by type string
     * 
     * @param type type string
     * @return corresponding enum value, returns STANDARD if not found
     */
    public static LinkLengthTypeEnum fromType(String type) {
        if (type == null || type.isBlank()) {
            return STANDARD;
        }
        
        for (LinkLengthTypeEnum lengthType : values()) {
            if (lengthType.getType().equals(type.trim())) {
                return lengthType;
            }
        }
        
        return STANDARD;
    }

    /**
     * Check if it's a long link type
     * 
     * @param type type string
     * @return true if it's a long link, false if it's a standard link
     */
    public static boolean isLongType(String type) {
        return LONG.equals(fromType(type));
    }

    /**
     * Check if callback configuration is needed
     * 
     * @param type type string
     * @return true if callback configuration is needed, false if not needed
     */
    public static boolean needsCallback(String type) {
        return fromType(type).isNeedCallback();
    }
}
