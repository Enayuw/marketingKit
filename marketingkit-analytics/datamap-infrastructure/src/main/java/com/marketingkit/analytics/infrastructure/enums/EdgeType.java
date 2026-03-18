package com.marketingkit.analytics.infrastructure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Edge Type Enum
 * 
 * Defines the types of edges in link templates and links.
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Getter
@AllArgsConstructor
public enum EdgeType {
    
    /**
     * Solid edge - required connection
     */
    SOLID("SOLID", "Solid edge (required)"),
    
    /**
     * Dashed edge - optional connection
     */
    DASHED("DASHED", "Dashed edge (optional)");
    
    /**
     * Edge type code
     */
    private final String code;
    
    /**
     * Edge type description
     */
    private final String description;
    
    /**
     * Get EdgeType by code
     * 
     * @param code edge type code
     * @return EdgeType or null if not found
     */
    public static EdgeType getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (EdgeType type : values()) {
            if (type.getCode().equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
    
    /**
     * Check if the given code is SOLID type
     * 
     * @param code edge type code
     * @return true if SOLID
     */
    public static boolean isSolid(String code) {
        return SOLID.getCode().equalsIgnoreCase(code);
    }
    
    /**
     * Check if the given code is DASHED type
     * 
     * @param code edge type code
     * @return true if DASHED
     */
    public static boolean isDashed(String code) {
        return DASHED.getCode().equalsIgnoreCase(code);
    }
    
    /**
     * Check if this edge type is solid
     * 
     * @return true if SOLID
     */
    public boolean isSolid() {
        return this == SOLID;
    }
    
    /**
     * Check if this edge type is dashed
     * 
     * @return true if DASHED
     */
    public boolean isDashed() {
        return this == DASHED;
    }
}
