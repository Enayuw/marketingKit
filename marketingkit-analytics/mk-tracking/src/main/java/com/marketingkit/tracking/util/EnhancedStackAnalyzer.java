package com.marketingkit.tracking.util;

import com.marketingkit.tracking.model.indicator.NodeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Enhanced stack analyzer with improved node type detection and precise method location
 * Handles AOP proxies, framework layers, and provides accurate node identification
 */
public class EnhancedStackAnalyzer {
    
    private static final Logger debugLogger = LoggerFactory.getLogger("mc-trace-debug");
    private static final NodeAnalysisCache cache = NodeAnalysisCache.getInstance();
    
    // Framework packages to skip
    private static final Set<String> FRAMEWORK_PACKAGES = new HashSet<>(Arrays.asList(
        "com.marketingkit.tracking",
        "java.",
        "javax.",
        "org.springframework",
        "org.apache",
        "com.sun",
        "sun.",
        "jdk.",
        "com.sun.proxy",
        "org.springframework.cglib",
        "net.sf.cglib"
    ));
    
    // Proxy class patterns
    private static final Set<String> PROXY_PATTERNS = new HashSet<>(Arrays.asList(
        "$$EnhancerBySpringCGLIB$$",
        "$$FastClassBySpringCGLIB$$",
        "$Proxy",
        "CGLIB$$"
    ));
    
    // Annotation class names
    private static final String REST_CONTROLLER_ANNOTATION = "org.springframework.web.bind.annotation.RestController";
    private static final String RABBIT_LISTENER_ANNOTATION = "org.springframework.amqp.rabbit.annotation.RabbitListener";
    private static final String ROCKET_MQ_LISTENER_ANNOTATION = "org.apache.rocketmq.spring.annotation.RocketMQMessageListener";
    private static final String ROCKETMQ_LISTENER_INTERFACE = "org.apache.rocketmq.spring.core.RocketMQListener";
    private static final String ELASTIC_JOB_CLASS = "com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob";
    
    /**
     * Analyze stack trace to determine both node type and node code with enhanced precision
     * 
     * @return NodeAnalysisResult containing both nodeType and nodeCode
     */
    public static NodeAnalysisResult analyzeNode() {
        return analyzeNode(false);
    }
    
    /**
     * Analyze stack trace to determine both node type and node code with enhanced precision and debug option
     * 
     * @param debug enable debug logging
     * @return NodeAnalysisResult containing both nodeType and nodeCode
     */
    public static NodeAnalysisResult analyzeNode(boolean debug) {
        long startTime = System.nanoTime();
        
        try {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            
            if (debug) {
                debugLogger.warn("=== Enhanced Stack Analysis Debug Mode ===");
                debugLogger.warn("Total stack elements: {}", stackTrace.length);
            }
            
            // Traverse entire stack to find the correct node type
            for (StackTraceElement element : stackTrace) {
                String className = element.getClassName();
                String methodName = element.getMethodName();
                
                if (debug) {
                    debugLogger.warn("Checking element: {}.{}", className, methodName);
                }
                
                // Skip framework packages
                if (isFrameworkClass(className)) {
                    if (debug) {
                        debugLogger.warn("Skipping framework class: {}", className);
                    }
                    continue;
                }
                
                // Skip proxy classes
                if (isProxyClass(className)) {
                    if (debug) {
                        debugLogger.warn("Skipping proxy class: {}", className);
                    }
                    continue;
                }
                
                // Check cache first
                String cacheKey = className + "." + methodName;
                NodeType cachedNodeType = cache.getAnalysisResult(cacheKey);
                if (cachedNodeType != null && cachedNodeType != NodeType.UNKNOWN) {
                    cache.recordCacheHit();
                    if (debug) {
                        debugLogger.warn("Cache hit for: {}", cacheKey);
                    }
                    
                    String nodeCode = extractNodeCode(className, methodName);
                    return new NodeAnalysisResult(
                        cachedNodeType.getCode(), 
                        nodeCode, 
                        cachedNodeType
                    );
                }else if (cachedNodeType == NodeType.UNKNOWN) {
                    cache.recordCacheUnknown();
                    if (debug) {
                        debugLogger.warn("Cache unknown for: {}", cacheKey);
                    }
                    continue;
                } else {
                    cache.recordCacheMiss();
                    if (debug) {
                        debugLogger.warn("Cache miss for: {}", cacheKey);
                    }
                }
                
                // Perform enhanced analysis
                NodeType nodeType = performEnhancedAnalysis(className, methodName, debug);
                
                // Cache the result
                cache.cacheAnalysisResult(cacheKey, nodeType);
                
                if(nodeType == NodeType.UNKNOWN) {
                    if (debug) {
                        debugLogger.warn("Cache unknown for: {}", cacheKey);
                    }
                    continue;
                }
                
                // If we found a specific node type, return it
                if (nodeType != null) {
                    String nodeCode = extractNodeCode(className, methodName);
                    if (debug) {
                        debugLogger.warn("Found specific node type: {} for {}.{}", nodeType, className, methodName);
                    }
                    return new NodeAnalysisResult(nodeType.getCode(), nodeCode, nodeType);
                }
            }
            
            // If no specific node type found, use default
            if (debug) {
                debugLogger.warn("No specific node type found in entire stack, using default UNKNOWN");
            }   
            return new NodeAnalysisResult(NodeType.UNKNOWN.getCode(), "Unknown.unknown", NodeType.UNKNOWN);
            
        } finally {
            long endTime = System.nanoTime();
            long durationMs = (endTime - startTime) / 1_000_000;
            cache.recordAnalysisTime(durationMs);
            
            if (debug) {
                debugLogger.warn("Enhanced stack analysis completed in {}ms", durationMs);
            }
        }
    }
    
    
    /**
     * Check if class is a framework class
     */
    private static boolean isFrameworkClass(String className) {
        for (String frameworkPackage : FRAMEWORK_PACKAGES) {
            if (className.startsWith(frameworkPackage)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Check if class is a proxy class
     */
    private static boolean isProxyClass(String className) {
        for (String proxyPattern : PROXY_PATTERNS) {
            if (className.contains(proxyPattern)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Perform enhanced analysis with improved node type detection
     */
    private static NodeType performEnhancedAnalysis(String className, String methodName, boolean debug) {
        try {
            Class<?> clazz = Class.forName(className);
            
            if (debug) {
                debugLogger.warn("Analyzing class: {}", className);
            }
            
            // Check for @RestController annotation (API)
            if (hasAnnotation(clazz, REST_CONTROLLER_ANNOTATION)) {
                if (debug) {
                    debugLogger.warn("Found @RestController in class: {}", className);
                }
                return NodeType.API;
            }
            
            // Check for ElasticJob inheritance (Job)
            if (isElasticJob(clazz)) {
                if (debug) {
                    debugLogger.warn("Found ElasticJob inheritance in class: {}", className);
                }
                return NodeType.JOB;
            }
            
            // Check for @RocketMQMessageListener annotation (RocketMQ - class level only)
            if (hasAnnotation(clazz, ROCKET_MQ_LISTENER_ANNOTATION)) {
                if (debug) {
                    debugLogger.warn("Found @RocketMQMessageListener in class: {}", className);
                }
                return NodeType.ROCKETMQ;
            }

            // Check if class implements RocketMQListener interface
            if (implementsInterface(clazz, ROCKETMQ_LISTENER_INTERFACE)) {
                if (debug) {
                    debugLogger.warn("Found RocketMQListener interface in class: {}", className);
                }
                return NodeType.ROCKETMQ;
            }
            
            // Check for @RabbitListener annotation (RabbitMQ - class or method level)
            if (hasAnnotation(clazz, RABBIT_LISTENER_ANNOTATION) || 
                hasMethodAnnotation(clazz, methodName, RABBIT_LISTENER_ANNOTATION)) {
                if (debug) {
                    debugLogger.warn("Found @RabbitListener in class or method: {}.{}", className, methodName);
                }
                return NodeType.RABBITMQ;
            }
            
            if (debug) {
                debugLogger.warn("No specific node type found for: {}.{}", className, methodName);
            }
            
            return NodeType.UNKNOWN;
            
        } catch (ClassNotFoundException e) {
            debugLogger.warn("Class not found: {}", className);
            return NodeType.UNKNOWN;
        } catch (Exception e) {
            debugLogger.warn("Error analyzing class {}: {}", className, e.getMessage());
            return NodeType.UNKNOWN;
        }
    }
    
    /**
     * Extract node code from class name and method name
     */
    private static String extractNodeCode(String className, String methodName) {
        String simpleClassName = className.substring(className.lastIndexOf('.') + 1);
        return simpleClassName + "." + methodName;
    }
    
    /**
     * Check if class has specific annotation
     */
    @SuppressWarnings("unchecked")
    private static boolean hasAnnotation(Class<?> clazz, String annotationClassName) {
        try {
            Class<?> annotationClass = Class.forName(annotationClassName);
            return clazz.isAnnotationPresent((Class<? extends Annotation>) annotationClass);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if class implements specific interface
     */
    private static boolean implementsInterface(Class<?> clazz, String interfaceName) {
        try {
            Class<?> interfaceClass = Class.forName(interfaceName);
            return interfaceClass.isAssignableFrom(clazz);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if method has specific annotation
     */
    @SuppressWarnings("unchecked")
    private static boolean hasMethodAnnotation(Class<?> clazz, String methodName, String annotationClassName) {
        try {
            Class<?> annotationClass = Class.forName(annotationClassName);
            Method[] methods = clazz.getDeclaredMethods();
            
            for (Method method : methods) {
                if (method.getName().equals(methodName) && 
                    method.isAnnotationPresent((Class<? extends Annotation>) annotationClass)) {
                    return true;
                }
            }
        } catch (Exception e) {
            // Ignore exceptions
        }
        return false;
    }
    
    /**
     * Check if class extends AbstractSimpleElasticJob
     */
    private static boolean isElasticJob(Class<?> clazz) {
        try {
            Class<?> elasticJobClass = Class.forName(ELASTIC_JOB_CLASS);
            return elasticJobClass.isAssignableFrom(clazz);
        } catch (Exception e) {
            return false;
        }
    }

    
    /**
     * Get performance statistics
     */
    public static NodeAnalysisCache.PerformanceStats getPerformanceStats() {
        return cache.getPerformanceStats();
    }
    
    /**
     * Clear cache (for testing)
     */
    public static void clearCache() {
        cache.clearCache();
    }
}
