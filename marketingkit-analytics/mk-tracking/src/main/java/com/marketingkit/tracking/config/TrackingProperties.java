package com.marketingkit.tracking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for tracking service
 * Can be configured in application.yml/properties
 */
@ConfigurationProperties(prefix = "marketingkit.tracking")
public class TrackingProperties {
    
    /**
     * Enable or disable tracking
     */
    private boolean enabled = true;
    
    /**
     * Enable debug mode
     */
    private boolean debug = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }
}

