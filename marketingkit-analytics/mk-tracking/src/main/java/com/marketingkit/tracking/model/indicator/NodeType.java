package com.marketingkit.tracking.model.indicator;

/**
 * Node type enumeration
 * Defines the different types of nodes in the system
 */
public enum NodeType {
    
    /**
     * API node - identified by @RestController annotation
     */
    API("API", "API Interface"),
    
    /**
     * Job node - identified by extending AbstractSimpleElasticJob
     */
    JOB("JOB", "Scheduled Job"),
    
    /**
     * RabbitMQ consumer node - identified by @RabbitListener annotation
     */
    RABBITMQ("RabbitMQ", "RabbitMQ Consumer"),
    
    /**
     * RocketMQ consumer node - identified by @RocketMQMessageListener annotation
     */
    ROCKETMQ("RocketMQ", "RocketMQ Consumer"),

    /**
     * Unknown node - identified by unknown node type
     */
    UNKNOWN("UNKNOWN", "Unknown");
    
    private final String code;
    private final String description;
    
    NodeType(String code, String description) {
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
     * Get node type by code
     */
    public static NodeType fromCode(String code) {
        for (NodeType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown node type code: " + code);
    }
}
