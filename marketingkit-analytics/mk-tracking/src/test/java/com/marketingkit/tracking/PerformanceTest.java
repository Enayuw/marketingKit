package com.marketingkit.tracking;

import com.marketingkit.tracking.model.indicator.DataFlowDirection;
import com.marketingkit.tracking.service.TrackingService;
import com.marketingkit.tracking.service.impl.TrackingServiceImpl;
import com.marketingkit.tracking.util.EnhancedStackAnalyzer;
import com.marketingkit.tracking.util.NodeAnalysisCache;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Performance and memory test for tracking service
 * Tests execution time, throughput, cache hit rate, and memory usage
 */
public class PerformanceTest {
    
    private static final TrackingService trackingService = new TrackingServiceImpl();
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    
    public static void main(String[] args) throws Exception {
        System.out.println("=== Tracking Method Performance and Memory Test ===\n");
        
        // 1. Single call performance test
        testSingleCallPerformance();
        
        // 2. Cache hit rate test
        testCacheHitRate();
        
        // 3. Concurrent performance test
        testConcurrentPerformance();
        
        // 4. Memory usage test
        testMemoryUsage();
        
        // 5. Long-running memory growth test
        testLongRunningMemoryGrowth();
        
        System.out.println("\n=== Test Completed ===");
    }
    
    /**
     * Test single call performance
     */
    private static void testSingleCallPerformance() {
        System.out.println("1. Single Call Performance Test");
        System.out.println("----------------------------------------");
        
        // Warm up
        for (int i = 0; i < 10; i++) {
            trackingService.trackDetailedLog(
                DataFlowDirection.IN, "TEST_API", "test", "test content", false, 100L, "batch_test");
        }
        
        // Clear cache, test cold start
        EnhancedStackAnalyzer.clearCache();
        
        // Test cold start (cache miss)
        int coldStartRuns = 100;
        long startTime = System.nanoTime();
        for (int i = 0; i < coldStartRuns; i++) {
            trackingService.trackDetailedLog(
                DataFlowDirection.IN, "TEST_API", "test", "test content", false, 100L, "batch_test");
        }
        long coldStartTime = System.nanoTime() - startTime;
        double coldStartAvg = (coldStartTime / 1_000_000.0) / coldStartRuns;
        
        // Test warm start (cache hit)
        int warmStartRuns = 10000;
        startTime = System.nanoTime();
        for (int i = 0; i < warmStartRuns; i++) {
            trackingService.trackDetailedLog(
                DataFlowDirection.IN, "TEST_API", "test", "test content", false, 100L, "batch_test");
        }
        long warmStartTime = System.nanoTime() - startTime;
        double warmStartAvg = (warmStartTime / 1_000_000.0) / warmStartRuns;
        
        NodeAnalysisCache.PerformanceStats stats = EnhancedStackAnalyzer.getPerformanceStats();
        
        System.out.printf("Cold Start (first call, cache miss):\n");
        System.out.printf("  - Call count: %d\n", coldStartRuns);
        System.out.printf("  - Total time: %.2f ms\n", coldStartTime / 1_000_000.0);
        System.out.printf("  - Average time: %.3f ms/call\n", coldStartAvg);
        System.out.printf("\nWarm Start (cache hit):\n");
        System.out.printf("  - Call count: %d\n", warmStartRuns);
        System.out.printf("  - Total time: %.2f ms\n", warmStartTime / 1_000_000.0);
        System.out.printf("  - Average time: %.3f ms/call\n", warmStartAvg);
        System.out.printf("  - Throughput: %.0f calls/sec\n", 1000.0 / warmStartAvg);
        System.out.printf("\nCache Statistics:\n");
        System.out.printf("  - Cache hit rate: %.2f%%\n", stats.getHitRate());
        System.out.printf("  - Cache size: %d entries\n", stats.getCacheSize());
        System.out.println();
    }
    
    /**
     * Test cache hit rate
     */
    private static void testCacheHitRate() {
        System.out.println("2. Cache Hit Rate Test");
        System.out.println("----------------------------------------");
        
        EnhancedStackAnalyzer.clearCache();
        
        // Use different calls to simulate different call locations
        int uniqueMethods = 100;
        int callsPerMethod = 100;
        
        for (int method = 0; method < uniqueMethods; method++) {
            for (int call = 0; call < callsPerMethod; call++) {
                // Note: actual calls are still from the same location, just simulating different call scenarios
                trackingService.trackDetailedLog(
                    DataFlowDirection.IN, "TEST_API", "test", "test content", false, 100L, "batch_test");
            }
        }
        
        NodeAnalysisCache.PerformanceStats stats = EnhancedStackAnalyzer.getPerformanceStats();
        
        System.out.printf("Total calls: %d\n", uniqueMethods * callsPerMethod);
        System.out.printf("Unique methods: %d (actual depends on call location)\n", stats.getCacheSize());
        System.out.printf("Cache hits: %d\n", stats.getCacheHits());
        System.out.printf("Cache misses: %d\n", stats.getCacheMisses());
        System.out.printf("Cache hit rate: %.2f%%\n", stats.getHitRate());
        System.out.println();
    }
    
    /**
     * Test concurrent performance
     */
    private static void testConcurrentPerformance() throws InterruptedException {
        System.out.println("3. Concurrent Performance Test");
        System.out.println("----------------------------------------");
        
        EnhancedStackAnalyzer.clearCache();
        
        int threadCount = 50;
        int callsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicLong successCount = new AtomicLong(0);
        AtomicLong errorCount = new AtomicLong(0);
        
        long startTime = System.nanoTime();
        
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < callsPerThread; j++) {
                        trackingService.trackDetailedLog(
                            DataFlowDirection.IN, "TEST_API", "test", "test content", false, 100L, "batch_test");
                        successCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();
        
        long totalTime = System.nanoTime() - startTime;
        long totalCalls = threadCount * callsPerThread;
        
        NodeAnalysisCache.PerformanceStats stats = EnhancedStackAnalyzer.getPerformanceStats();
        
        System.out.printf("Thread count: %d\n", threadCount);
        System.out.printf("Calls per thread: %d\n", callsPerThread);
        System.out.printf("Total calls: %d\n", totalCalls);
        System.out.printf("Successful calls: %d\n", successCount.get());
        System.out.printf("Failed calls: %d\n", errorCount.get());
        System.out.printf("Total time: %.2f ms\n", totalTime / 1_000_000.0);
        System.out.printf("Average time: %.3f ms/call\n", (totalTime / 1_000_000.0) / totalCalls);
        System.out.printf("Throughput: %.0f calls/sec\n", (totalCalls * 1_000_000_000.0) / totalTime);
        System.out.printf("Cache hit rate: %.2f%%\n", stats.getHitRate());
        System.out.printf("Cache size: %d entries\n", stats.getCacheSize());
        System.out.println();
    }
    
    /**
     * Test memory usage
     */
    private static void testMemoryUsage() {
        System.out.println("4. Memory Usage Test");
        System.out.println("----------------------------------------");
        
        // Force GC
        System.gc();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        MemoryUsage before = memoryBean.getHeapMemoryUsage();
        
        EnhancedStackAnalyzer.clearCache();
        
        // Execute many calls to create cache entries
        int uniqueCallSites = 1000;
        for (int i = 0; i < uniqueCallSites; i++) {
            // Each call will try to create cache (if call location is different)
            // In actual cases, same call location will only be cached once
            trackingService.trackDetailedLog(
                DataFlowDirection.IN, "TEST_API" + i, "test", "test content", false, 100L, "batch_test");
        }
        
        // Force GC
        System.gc();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        MemoryUsage after = memoryBean.getHeapMemoryUsage();
        long afterCacheSize = EnhancedStackAnalyzer.getPerformanceStats().getCacheSize();
        
        long usedBefore = before.getUsed();
        long usedAfter = after.getUsed();
        long memoryIncrease = usedAfter - usedBefore;
        
        System.out.printf("Memory usage before call: %d MB\n", usedBefore / 1024 / 1024);
        System.out.printf("Memory usage after call: %d MB\n", usedAfter / 1024 / 1024);
        System.out.printf("Memory growth: %d MB\n", memoryIncrease / 1024 / 1024);
        System.out.printf("Cache entries: %d\n", afterCacheSize);
        if (afterCacheSize > 0) {
            System.out.printf("Average memory per cache entry: %.2f KB\n", (double) memoryIncrease / 1024 / afterCacheSize);
        }
        System.out.println();
    }
    
    /**
     * Test long-running memory growth
     */
    private static void testLongRunningMemoryGrowth() {
        System.out.println("5. Long-Running Memory Growth Test");
        System.out.println("----------------------------------------");
        
        EnhancedStackAnalyzer.clearCache();
        
        // Simulate long-running, continuously calling different tracking locations
        int iterations = 10;
        List<Long> memorySamples = new ArrayList<>();
        List<Integer> cacheSizeSamples = new ArrayList<>();
        
        for (int iter = 0; iter < iterations; iter++) {
            // Create 100 new call locations per iteration (simulation)
            for (int i = 0; i < 100; i++) {
                trackingService.trackDetailedLog(
                    DataFlowDirection.IN, "TEST_API" + iter + "_" + i, "test", "test content", false, 100L, "batch_test");
            }
            
            // Force GC and record memory
            System.gc();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            MemoryUsage memory = memoryBean.getHeapMemoryUsage();
            int cacheSize = EnhancedStackAnalyzer.getPerformanceStats().getCacheSize();
            
            memorySamples.add(memory.getUsed());
            cacheSizeSamples.add(cacheSize);
        }
        
        System.out.println("Iteration | Memory(MB) | Cache Size");
        System.out.println("----------------------------------------");
        for (int i = 0; i < iterations; i++) {
            System.out.printf("  %2d      |  %10d  |  %d\n", 
                i + 1, memorySamples.get(i) / 1024 / 1024, cacheSizeSamples.get(i));
        }
        
        long initialMemory = memorySamples.get(0);
        long finalMemory = memorySamples.get(memorySamples.size() - 1);
        long memoryGrowth = finalMemory - initialMemory;
        
        System.out.println("----------------------------------------");
        System.out.printf("Initial memory: %d MB\n", initialMemory / 1024 / 1024);
        System.out.printf("Final memory: %d MB\n", finalMemory / 1024 / 1024);
        System.out.printf("Memory growth: %d MB\n", memoryGrowth / 1024 / 1024);
        System.out.printf("Final cache size: %d entries\n", cacheSizeSamples.get(cacheSizeSamples.size() - 1));
        
        if (memoryGrowth > 50 * 1024 * 1024) { // Over 50MB
            System.out.println("\nWARNING: Memory growth exceeds 50MB, possible memory leak!");
        }
        
        System.out.println();
    }
}
