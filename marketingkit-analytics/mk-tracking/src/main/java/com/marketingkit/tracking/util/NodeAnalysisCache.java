package com.marketingkit.tracking.util;

import com.marketingkit.tracking.model.indicator.NodeType;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simplified high-performance cache for node analysis results
 * Thread-safe and optimized for concurrent access
 */
public class NodeAnalysisCache {
    
    private static final NodeAnalysisCache INSTANCE = new NodeAnalysisCache();
    
    // Cache for analysis results - key: className.methodName, value: NodeType
    private final ConcurrentHashMap<String, NodeType> cache = new ConcurrentHashMap<>();
    
    // Performance statistics
    private final AtomicLong cacheHits = new AtomicLong(0);
    private final AtomicLong cacheMisses = new AtomicLong(0);
    private final AtomicLong cacheUnknown = new AtomicLong(0);
    private final AtomicLong totalAnalysisTime = new AtomicLong(0);
    
    private NodeAnalysisCache() {
        // Private constructor for singleton
    }
    
    public static NodeAnalysisCache getInstance() {
        return INSTANCE;
    }
    
    /**
     * Get cached analysis result
     */
    public NodeType getAnalysisResult(String key) {
        return cache.get(key);
    }
    
    /**
     * Cache analysis result
     */
    public void cacheAnalysisResult(String key, NodeType nodeType) {
        cache.put(key, nodeType);
    }
    
    /**
     * Record cache hit
     */
    public void recordCacheHit() {
        cacheHits.incrementAndGet();
    }
    
    /**
     * Record cache miss
     */
    public void recordCacheMiss() {
        cacheMisses.incrementAndGet();
    }
    
    /** 
     * Record cache unknown
     */
    public void recordCacheUnknown() {
        cacheUnknown.incrementAndGet();
    }
    
    /**
     * Record analysis time
     */
    public void recordAnalysisTime(long timeMs) {
        totalAnalysisTime.addAndGet(timeMs);
    }
    
    /**
     * Get performance statistics
     */
    public PerformanceStats getPerformanceStats() {
        long hits = cacheHits.get();
        long misses = cacheMisses.get();
        long total = hits + misses;
        
        return new PerformanceStats(
            hits,
            misses,
            total > 0 ? (double) hits / total * 100 : 0.0,
            totalAnalysisTime.get(),
            cache.size()
        );
    }
    
    /**
     * Clear cache (for testing)
     */
    public void clearCache() {
        cache.clear();
        cacheHits.set(0);
        cacheMisses.set(0);
        totalAnalysisTime.set(0);
    }
    
    /**
     * Simplified performance statistics
     */
    public static class PerformanceStats {
        private final long cacheHits;
        private final long cacheMisses;
        private final double hitRate;
        private final long totalAnalysisTimeMs;
        private final int cacheSize;
        
        public PerformanceStats(long cacheHits, long cacheMisses, double hitRate, 
                              long totalAnalysisTimeMs, int cacheSize) {
            this.cacheHits = cacheHits;
            this.cacheMisses = cacheMisses;
            this.hitRate = hitRate;
            this.totalAnalysisTimeMs = totalAnalysisTimeMs;
            this.cacheSize = cacheSize;
        }
        
        public long getCacheHits() { return cacheHits; }
        public long getCacheMisses() { return cacheMisses; }
        public double getHitRate() { return hitRate; }
        public long getTotalAnalysisTimeMs() { return totalAnalysisTimeMs; }
        public int getCacheSize() { return cacheSize; }
        
        @Override
        public String toString() {
            return String.format("Cache Stats: Hits=%d, Misses=%d, HitRate=%.2f%%, " +
                               "TotalTime=%dms, CacheSize=%d",
                               cacheHits, cacheMisses, hitRate, totalAnalysisTimeMs, cacheSize);
        }
    }
}