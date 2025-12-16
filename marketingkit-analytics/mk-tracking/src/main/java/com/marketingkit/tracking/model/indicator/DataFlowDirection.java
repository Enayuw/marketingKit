package com.marketingkit.tracking.model.indicator;

/**
 * Data flow direction enumeration
 * Defines the direction of data flow in the system
 */
public enum DataFlowDirection {
    
    /**
     * Incoming data flow
     */
    IN("IN", "Incoming"),
    
    /**
     * Outgoing data flow
     */
    OUT("OUT", "Outgoing"),
    
    /**
     * Bidirectional data flow
     */
    BIDIRECTIONAL("BIDIRECTIONAL", "Bidirectional");
    
    private final String code;
    private final String description;
    
    DataFlowDirection(String code, String description) {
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
     * Get data flow direction by code
     */
    public static DataFlowDirection fromCode(String code) {
        for (DataFlowDirection direction : values()) {
            if (direction.getCode().equals(code)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown data flow direction code: " + code);
    }
}
