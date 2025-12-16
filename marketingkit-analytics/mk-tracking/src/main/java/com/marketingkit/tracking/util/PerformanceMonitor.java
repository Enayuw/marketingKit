package com.marketingkit.tracking.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Performance monitoring utility for tracking operations
 */
public class PerformanceMonitor {
    
    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitor.class);
    private static final Logger debugLogger = LoggerFactory.getLogger("mc-trace-debug");
    
    /**
     * Log performance statistics
     */
    public static void logPerformanceStats() {
        NodeAnalysisCache.PerformanceStats stats = EnhancedStackAnalyzer.getPerformanceStats();
        
        logger.warn("=== Tracking Performance Statistics ===");
        logger.warn("Cache Hit Rate: {:.2f}%", stats.getHitRate());
        logger.warn("Cache Hits: {}, Cache Misses: {}", stats.getCacheHits(), stats.getCacheMisses());
        logger.warn("Total Analysis Time: {}ms", stats.getTotalAnalysisTimeMs());
        logger.warn("Cache Size: {}", stats.getCacheSize());
        
        if (stats.getCacheHits() + stats.getCacheMisses() > 0) {
            double avgTimePerAnalysis = (double) stats.getTotalAnalysisTimeMs() / 
                                      (stats.getCacheHits() + stats.getCacheMisses());
            logger.warn("Average Analysis Time: {:.2f}ms", avgTimePerAnalysis);
        }
    }
    
    /**
     * Log detailed performance statistics for debugging
     */
    public static void logDetailedPerformanceStats() {
        NodeAnalysisCache.PerformanceStats stats = EnhancedStackAnalyzer.getPerformanceStats();
        
        debugLogger.warn("=== Detailed Performance Statistics ===");
        debugLogger.warn("{}", stats.toString());
        
        // Additional performance insights
        if (stats.getCacheHits() > 0) {
            double cacheEfficiency = (double) stats.getCacheHits() / 
                                   (stats.getCacheHits() + stats.getCacheMisses()) * 100;
            debugLogger.warn("Cache Efficiency: {:.2f}%", cacheEfficiency);
        }
        
        if (stats.getTotalAnalysisTimeMs() > 0) {
            long totalOperations = stats.getCacheHits() + stats.getCacheMisses();
            if (totalOperations > 0) {
                double avgTimePerOperation = (double) stats.getTotalAnalysisTimeMs() / totalOperations;
                debugLogger.warn("Average Time per Operation: {:.2f}ms", avgTimePerOperation);
                
                if (avgTimePerOperation > 1.0) {
                    debugLogger.warn("WARNING: Average analysis time exceeds 1ms target!");
                }
            }
        }
    }
    
    /**
     * Reset performance statistics
     */
    public static void resetPerformanceStats() {
        EnhancedStackAnalyzer.clearCache();
        logger.warn("Performance statistics reset");
    }
}
