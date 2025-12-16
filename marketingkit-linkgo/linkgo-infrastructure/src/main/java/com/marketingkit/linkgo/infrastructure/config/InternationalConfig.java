package com.marketingkit.linkgo.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * International Configuration Properties
 */
@Data
@Component
@ConfigurationProperties(prefix = "international")
public class InternationalConfig {
    
    /**
     * International type: inner, open
     */
    private String type;
    
    /**
     * Check if the international type is 'open'
     * @return true if type is 'open', false otherwise
     */
    public boolean isOpenType() {
        return "open".equalsIgnoreCase(type);
    }
}
