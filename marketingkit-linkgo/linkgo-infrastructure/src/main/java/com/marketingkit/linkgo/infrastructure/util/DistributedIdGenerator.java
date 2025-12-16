package com.marketingkit.linkgo.infrastructure.util;

import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.db.po.WorkerNode;
import com.marketingkit.linkgo.infrastructure.service.WorkerNodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.management.ManagementFactory;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Distributed ID Generator
 * Combines ideas from Meituan's Leaf and Baidu's UidGenerator
 * Supports:
 * 1. Unique IDs across different service instances in a cluster environment
 * 2. ID isolation between different business lines
 * 3. Clock callback handling
 * 4. Suitable for server deployment environments (including containerized environments)
 * <p>
 * ID structure: Sign bit(1) + Timestamp(41) + Worker ID(10) + Sequence number(12)
 * - Sign bit: Always 0
 * - Timestamp: 41 bits, can be used for 69 years
 * - Worker ID: 10 bits, 5 bits for data center ID + 5 bits for machine ID, supports up to 32 data centers, each with 32 machines
 * - Sequence number: 12 bits, up to 4096 IDs can be generated per millisecond
 */
@Slf4j
@Component
public class DistributedIdGenerator {

    /**
     * Static instance for static method calls
     */
    private static DistributedIdGenerator instance;
    
    /**
     * Initialization status flag
     */
    private volatile boolean initialized = false;
    
    /**
     * Initialization lock object
     */
    private final Object initLock = new Object();

    /**
     * Start timestamp (2025-01-01)
     */
    private final long startEpoch = 1735660800000L;

    /**
     * Bits occupied by machine ID
     */
    private final long workerIdBits = 5L;

    /**
     * Bits occupied by data center ID
     */
    private final long dataCenterIdBits = 5L;

    /**
     * Bits occupied by sequence number
     */
    private final long sequenceBits = 12L;

    /**
     * Machine ID left shift bits
     */
    private final long workerIdShift = sequenceBits;

    /**
     * Data center ID left shift bits
     */
    private final long dataCenterIdShift = sequenceBits + workerIdBits;

    /**
     * Timestamp left shift bits
     */
    private final long timestampLeftShift = sequenceBits + workerIdBits + dataCenterIdBits;

    /**
     * Sequence mask to ensure sequence number doesn't exceed range, max value 4095
     */
    private final long sequenceMask = ~(-1L << sequenceBits);

    /**
     * Worker machine ID
     */
    private long workerId;

    /**
     * Data center ID
     */
    private long dataCenterId;

    /**
     * Sequence number
     */
    private long sequence = 0L;

    /**
     * Timestamp of last ID generation
     */
    private long lastTimestamp = -1L;

    /**
     * Maximum tolerable clock callback time (milliseconds) when encountering clock rollback
     */
    private final long maxBackwardMillis = 10L;

    /**
     * Whether snowflake ID generation is allowed
     */
    private volatile boolean snowflakeIdGenerationEnabled = true;

    /**
     * Worker node service
     */
    @Resource
    private WorkerNodeService workerNodeService;

    @Resource
    private RedisClient redisClient;

    /**
     * Instance unique identifier
     */
    private String instanceId;

    /**
     * Distributed lock value (unique identifier)
     */
    private String lockValue;

    /**
     * Worker node ID in database
     */
    private Long workerNodeId;

    /**
     * Distributed lock key name
     */
    private static final String DISTRIBUTED_LOCK_KEY = "linkgo:id:generator:lock";

    /**
     * Distributed lock expiration time (seconds)
     */
    private static final int LOCK_EXPIRY_SECONDS = 10;

    /**
     * Maximum retry times for acquiring lock
     */
    private static final int MAX_LOCK_RETRY_TIMES = 10;

    /**
     * Retry interval for acquiring lock (milliseconds)
     */
    private static final long LOCK_RETRY_INTERVAL_MS = 1000;

    /**
     * Maximum wait time for service initialization (milliseconds) - 10 seconds
     */
    private static final long MAX_WAIT_FOR_INIT_MS = 10000L;

    /**
     * Interval for checking initialization status (milliseconds)
     */
    private static final long INIT_CHECK_INTERVAL_MS = 100L;

    /**
     * Constructor, initializes static instance
     */
    public DistributedIdGenerator() {
        instance = this;
    }

    /**
     * Static method: Get next snowflake algorithm ID (numeric form)
     * Provides convenient static call method
     *
     * @return Snowflake algorithm ID
     */
    public static long nextId() {
        // If initialization is not complete, wait for initialization
        if (!instance.initialized) {
            return instance.waitAndGenerateId();
        }

        return instance.generateNextId();
    }

    /**
     * Wait for initialization to complete and generate ID
     * 
     * @return Generated ID
     */
    private long waitAndGenerateId() {
        long waitTime = 0;
        while (!initialized && waitTime < MAX_WAIT_FOR_INIT_MS) {
            try {
                TimeUnit.MILLISECONDS.sleep(INIT_CHECK_INTERVAL_MS);
                waitTime += INIT_CHECK_INTERVAL_MS;
                
                // If initialization is complete, generate ID and return
                if (initialized) {
                    return generateNextId();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Waiting for ID generator initialization was interrupted");
                throw new RuntimeException("Waiting for ID generator initialization was interrupted", e);
            }
        }
        
        // Timeout check
        if (!initialized) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Waiting for ID generator initialization timed out(" + MAX_WAIT_FOR_INIT_MS + "ms)"));
            throw new RuntimeException("Waiting for ID generator initialization timed out, please try again later");
        }
        
        return generateNextId();
    }

    public void initRegister() {
        // Check if already initialized to avoid repeated initialization
        if (initialized) {
            log.warn("DistributedIdGenerator has been initialized, skipping repeated initialization");
            return;
        }
        
        synchronized (initLock) {
            // Double-check locking
            if (initialized) {
                return;
            }
            
            try {
                // Generate instance unique identifier
                instanceId = generateInstanceId();

                // Generate unique value for lock
                lockValue = UUID.randomUUID().toString();

                // Try to acquire distributed lock
                boolean locked = acquireDistributedLock();
                if (!locked) {
                    log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), "Failed to acquire distributed lock, ID generator initialization failed!"));
                    snowflakeIdGenerationEnabled = false;
                    return;
                }

                try {
                    // create worker node in database
                    registerInDatabase();
                    
                    // Only set initialization status to true if node registration is successful
                    if (snowflakeIdGenerationEnabled) {
                        initialized = true;
                    }
                } finally {
                    releaseDistributedLock();
                }
            } catch (Exception e) {
                log.error(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), 
                        "ID generator initialization exception: " + e.getMessage()), e);
                snowflakeIdGenerationEnabled = false;
            }
        }
    }

    /**
     * Try to acquire distributed lock
     *
     * @return Whether the lock was successfully acquired
     */
    private boolean acquireDistributedLock() {
        int retryCount = 0;
        while (retryCount < MAX_LOCK_RETRY_TIMES) {
            boolean success = redisClient.setnx(DISTRIBUTED_LOCK_KEY, lockValue, LOCK_EXPIRY_SECONDS);

            if (success) {
                log.info("Successfully acquired distributed lock, lock expiration time: {} minutes", LOCK_EXPIRY_SECONDS / 60);
                return true;
            }

            log.warn("Failed to acquire distributed lock, retrying... ({})", retryCount + 1);
            retryCount++;

            try {
                TimeUnit.MILLISECONDS.sleep(LOCK_RETRY_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                        "Lock retry was interrupted! Error message: " + e.getMessage()), e);
                return false;
            }
        }
        log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                "Still unable to acquire distributed lock after " + MAX_LOCK_RETRY_TIMES + " attempts!"));
        return false;
    }

    /**
     * Release distributed lock
     *
     * @return Whether the lock was successfully released
     */
    private boolean releaseDistributedLock() {
        try {
            return redisClient.unlock(DISTRIBUTED_LOCK_KEY, lockValue);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Exception occurred while releasing distributed lock! Error message: " + e.getMessage()), e);
            return false;
        }
    }


    public void destroyShutdown() {
        // First update timestamp, then mark as offline
        if (workerNodeId != null) {
            try {
                if (lastTimestamp > 0) {
                    log.info("Worker node last timestamp updated: {}, timestamp: {}", workerNodeId, lastTimestamp);
                }

                // Then mark as offline
                boolean success = workerNodeService.markNodeAsOffline(workerNodeId, lastTimestamp);
                if (success) {
                    log.info("Worker node has been marked as offline: {}", workerNodeId);
                } else {
                    log.warn("Failed to mark worker node as offline: {}", workerNodeId);
                }
            } catch (Exception e) {
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                        "Exception when marking worker node as offline! Error message: " + e.getMessage()), e);
            }
        }
    }

    /**
     * Generate distributed unique ID (Snowflake algorithm)
     * Instance method for internal and static method calls
     *
     * @return Distributed ID
     */
    public synchronized long generateNextId() {
        // Check if initialization is complete (no longer throws exception directly)
        if (!initialized) {
            return waitAndGenerateId();
        }

        // Check if ID generation is allowed
        if (!snowflakeIdGenerationEnabled) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Abnormality detected, short link generation function has been disabled!"));
            throw new RuntimeException("Abnormality detected, short link generation function has been disabled");
        }

        long timestamp = timeGen();

        // Handle clock callback
        if (timestamp < lastTimestamp) {
            long offset = lastTimestamp - timestamp;
            if (offset <= maxBackwardMillis) {
                // Clock callback within acceptable range, wait
                try {
                    TimeUnit.MILLISECONDS.sleep(offset);
                    timestamp = timeGen();
                    if (timestamp < lastTimestamp) {
                        throw new RuntimeException(
                                String.format("Clock still moving backwards after waiting %d milliseconds", offset));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Clock callback waiting was interrupted", e);
                }
            } else {
                // Clock callback exceeds tolerance range, need to re-register node
                log.warn("Detected severe clock callback: {}ms, will re-acquire worker node ID", offset);

                // Use database to mark current node as offline
                if (workerNodeId != null) {
                    workerNodeService.markNodeAsOffline(workerNodeId, lastTimestamp);
                }

                // Re-register node
                registerInDatabase();

                // Reset sequence number and last timestamp
                sequence = 0;
                lastTimestamp = timeGen();
                timestamp = lastTimestamp;
            }
        }

        // If generated in the same millisecond, increment sequence number
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & sequenceMask;
            // Sequence number used up in the same millisecond, wait for next millisecond
            if (sequence == 0) {
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            // Different millisecond, reset sequence number
            sequence = ThreadLocalRandom.current().nextLong(0, 2);
        }

        lastTimestamp = timestamp;

        // Assemble ID
        return ((timestamp - startEpoch) << timestampLeftShift)
                | (dataCenterId << dataCenterIdShift)
                | (workerId << workerIdShift)
                | sequence;
    }

    /**
     * Generate instance unique identifier
     */
    private String generateInstanceId() {
        return ManagementFactory.getRuntimeMXBean().getName() + "@" + System.currentTimeMillis();
    }

    /**
     * Register worker node in database
     */
    private void registerInDatabase() {
        try {
            // Register node
            WorkerNode node = workerNodeService.registerWorkerNode(instanceId, lastTimestamp);
            if (node == null) {
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), "Node registration exception, stopped generating ID"));
                snowflakeIdGenerationEnabled = false;
                return;
            }
            // Save node ID
            this.workerNodeId = node.getId();
            this.dataCenterId = node.getDataCenterId().longValue();
            this.workerId = node.getWorkerId().longValue();

            log.info("Worker node successfully registered in database - Node ID: {}, Data Center ID: {}, Worker Machine ID: {}",
                    workerNodeId, dataCenterId, workerId);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Worker node registration failed! Error message: " + e.getMessage()), e);
            snowflakeIdGenerationEnabled = false;
        }
    }

    /**
     * Get timestamp of next millisecond
     */
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    /**
     * Get current timestamp
     */
    private long timeGen() {
        return System.currentTimeMillis();
    }
} 