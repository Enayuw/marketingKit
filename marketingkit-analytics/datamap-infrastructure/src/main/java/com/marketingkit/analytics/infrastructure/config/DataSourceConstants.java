package com.marketingkit.analytics.infrastructure.config;

/**
 * DataSource Constants Definition
 * Centralized management of datasource names to avoid hardcoding
 * 
 * @author Austin
 * @since 2025/10/16
 */
public class DataSourceConstants {

    /**
     * Master DataSource - TiDB marketing database (default)
     * Purpose: Main business data operations
     */
    public static final String DS_MASTER = "master";

    /**
     * Marketing DataMap DataSource - Doris database
     * Purpose: Data warehouse for real-time analysis
     */
    public static final String DS_MARKETING_DATAMAP = "marketingDataMap";

    private DataSourceConstants() {
        // Utility class, prevent instantiation
    }
}
