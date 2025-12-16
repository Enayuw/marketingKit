package com.marketingkit.linkgo.domain.service.redis;


import com.marketingkit.linkgo.domain.service.redis.model.valobj.RateTimeUnitEnum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RedisClient {
    void set(String key, String value);

    /**
     * Write value with expiration time
     *
     * @param key     redis key
     * @param value   redis value
     * @param seconds seconds
     */
    void setex(String key, String value, int seconds);

    /**
     * Write only if key does not exist
     * Expiration time and write operation are not atomic
     *
     * @param key     redis key
     * @param value   redis value
     * @param seconds expiration time in seconds
     * @return true if successful, false if key already exists
     */
    Boolean setnx(String key, String value, int seconds);

    String get(String key);

    String get(String key, String typeNo);

    // delete key
    long del(String key);

    /**
     * INCR command is used to increment the integer value of a key by one. If the key does not exist, return 1
     *
     * @param key redis key
     * @return incremented value
     */
    Long incr(String key);

    /**
     * Increment by the passed amount
     *
     * @param key   redis key
     * @param number increment amount
     * @return incremented value
     */
    Long incrBy(String key, long number);

    /**
     * Add expiration time to key
     *
     * @param key     redis key
     * @param seconds expiration time in seconds
     * @return true if successful
     */
    Boolean expire(String key, int seconds);

    /**
     * Get all keys of the hash
     *
     * @param hkey hash key
     * @return list of keys
     */
    List<String> hkeys(String hkey);

    /**
     * Get the value of key in the hash
     *
     * @param hkey hash key
     * @param key field key
     * @return field value
     */
    String hget(String hkey, String key);

    /**
     * Set a key and value for hash
     *
     * @param hkey hash key
     * @param key field key
     * @param value field value
     * @return true if successful
     */
    Boolean hset(String hkey, String key, String value);

    String hset(String hkey, HashMap<String, String> map);

    /**
     * Delete key in hash
     *
     * @param hkey hash key
     * @param key field key
     * @return number of deleted fields
     */
    Long hdel(String hkey, String key);

    /**
     * Check if data key exists
     *
     * @param key redis key
     * @return true if exists
     */
    Boolean exists(String key);

    /**
     * Add a list to set
     *
     * @param key redis key
     * @param value list of values
     * @return number of successfully added elements
     */
    Long sadd(String key, List<String> value);

    /**
     * Add an array to set
     *
     * @param key redis key
     * @param member array of members
     * @return number of successfully added elements
     */
    Long saddMember(String key, String... member);

    /**
     * Check if the object exists in set
     *
     * @param key redis key
     * @param member member to check
     * @return true if member exists in set
     */
    Boolean sismember(String key, String member);

    /**
     * Return all members in set
     *
     * @param key redis key
     * @return set of all members
     */
    Set<String> smembers(String key);

    /**
     * Remove one or more random elements from the set with specified key, returns the removed elements
     */
    Set<String> spop(String key, int count);

    /**
     * Get the number of elements in set
     */
    Long scard(String key);

    void lock(String lockKey, String value);

    boolean lock(String lockKey, String requestId, Long milliseconds);

    boolean unlock(String lockKey, String requestId);

    void delBigSet(String bigSetKey, int deleteCount);

    void delBigHash(String bigSetKey, int deleteCount);

    /**
     * Rate limiting
     * @param rateLimiterKey rate limiter key
     * @param rateLimit rate limit amount
     * @param rateTime rate limit window time
     * @param rateTimeUnit rate limit time unit
     * @return true if acquired, false if rate limited
     */
    boolean tryAcquire(String rateLimiterKey, Integer rateLimit, Integer rateTime, RateTimeUnitEnum rateTimeUnit);

    Boolean expire(String key, String typeNo, int seconds);

}
