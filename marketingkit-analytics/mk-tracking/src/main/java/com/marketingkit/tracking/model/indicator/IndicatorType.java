package com.marketingkit.tracking.model.indicator;

/**
 * Indicator type enumeration
 * Defines the different types of indicators in the system
 */
public enum IndicatorType {
    
    /**
     * Detailed log indicator
     */
    DETAILED_LOG("DETAILED_LOG", "Detailed Log Indicator"),
    
    /**
     * Detailed business indicator
     */
    DETAILED_BUSINESS("DETAILED_BUSINESS", "Detailed Business Indicator"),
    
    /**
     * Tracking point indicator
     */
    TRACKING_POINT("TRACKING_POINT", "Tracking Point Indicator");
    
    private final String code;
    private final String description;
    
    IndicatorType(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Get indicator type by code
     */
    public static IndicatorType fromCode(String code) {
        for (IndicatorType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown indicator type code: " + code);
    }
}
