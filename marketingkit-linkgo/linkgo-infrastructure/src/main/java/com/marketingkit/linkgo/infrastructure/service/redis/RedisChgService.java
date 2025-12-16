package com.marketingkit.linkgo.infrastructure.service.redis;

import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.domain.service.redis.model.valobj.RateTimeUnitEnum;
import io.etcd.jetcd.shaded.javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis client
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "international.type", havingValue = "open")
public class RedisChgService implements RedisClient {

    private static final String LOCK_SUCCESS = "OK";
    private static final Long RELEASE_SUCCESS = 1L;
    private static final Long LOCK_WAIT_THRESHOLD = 30000L;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedisSerializer<Object> valueRedisSerializer;

    @Resource
    private RedissonClient redissonRW;

    @PostConstruct
    public void init() {
        log.info("RedisChgService init");
    }

    @Override
    public void set(String key, String value) {
        try {
            stringRedisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.warn("set error", e);
            try {
                stringRedisTemplate.opsForValue().set(key, value);
            } catch (Exception e1) {
                log.error("set error", e1);
            }
        }
    }
    @Override
    public void setex(String key, String value, int seconds) {
        stringRedisTemplate.opsForValue().set(key, value, seconds, TimeUnit.SECONDS);
    }

    @Override
    public Boolean setnx(String key, String value, int seconds) {
        return stringRedisTemplate.opsForValue().setIfAbsent(key, value, seconds, TimeUnit.SECONDS);
    }

    @Override
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    @Override
    public String get(String key, String typeNo) {
        return get(getUnionKey(key, typeNo));
    }

    //set the joint primary key
    public String getUnionKey(String key, String typeNo) {
        StringBuilder strBud = new StringBuilder();
        if (typeNo != null && !"".equals(typeNo.trim())) {
            strBud.append(typeNo).append("_");
        }
        strBud.append(key);
        return strBud.toString();
    }

    //delete the key
    @Override
    public long del(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            return result != null && result ? 1L : 0L;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * The INCR command is used to increment the integer value by a key. If the key does not exist, it is set to 0 before the operation is executed
     *
     * @param key
     * @return
     */
    @Override
    public Long incr(String key) {
        return incrBy(key, 1);
    }

    @Override
    public Long incrBy(String key, long number) {
        try {
            return redisTemplate.opsForValue().increment(key, number);
        } catch (Exception e) {
            log.warn("incrBy error", e);
            try {
                return redisTemplate.opsForValue().increment(key, number);
            } catch (Exception e1) {
                log.error("incrBy error", e1);
                return null;
            }
        }
    }
    @Override
    public Boolean expire(String key, int seconds) {
        return redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }
    @Override
    public Boolean expire(String key, String typeNo, int seconds) {
        return expire(getUnionKey(key, typeNo), seconds);
    }
    @Override
    public List<String> hkeys(String hkey) {
        HashOperations<String, String, Object> ops = stringRedisTemplate.opsForHash();
        Set<String> keys = ops.keys(hkey);
        return keys != null ? new ArrayList<>(keys) : new ArrayList<>();
    }

    @Override
    public String hget(String hkey, String key) {
        HashOperations<String, String, String> ops = stringRedisTemplate.opsForHash();
        return ops.get(hkey, key);
    }

    @Override
    public Boolean hset(String hkey, String key, String value) {
        HashOperations<String, String, String> ops = stringRedisTemplate.opsForHash();
        ops.put(hkey, key, value);
        return true;
    }

    @Override
    public String hset(String hkey, HashMap<String, String> map) {
        try {
            stringRedisTemplate.opsForHash().putAll(hkey, map);
            return "OK";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long hdel(String hkey, String key) {
        return redisTemplate.opsForHash().delete(hkey, key);
    }

    @Override
    public Boolean exists(String key) {
        Boolean bool = redisTemplate.hasKey(key);
        return bool != null && bool;
    }

    @Override
    public Long sadd(String key, List<String> value) {
        return stringRedisTemplate.opsForSet().add(key, value.toArray(new String[0]));
    }

    @Override
    public Long saddMember(String key, String... member) {
        return stringRedisTemplate.opsForSet().add(key, member);
    }

    @Override
    public Boolean sismember(String key, String member) {
        return stringRedisTemplate.opsForSet().isMember(key, member);
    }

    /**
     * 2022/11/17 15:53
     * returns all members in the collection
     */
    @Override
    public Set<String> smembers(String key) {
        return stringRedisTemplate.opsForSet().members(key);
    }

    /**
     * 2022/11/17 15:53
     * Removing one or more random elements of a specified key in a collection will return the removed elements after removal
     */
    @Override
    public Set<String> spop(String key, int count) {
        List<String> list = stringRedisTemplate.opsForSet().pop(key, count);
        return list == null ? Collections.emptySet() : new HashSet<>(list);
    }

    /**
     * 2022/9/1 17:55
     * obtain the number of set elements
     */
    @Override
    public Long scard(String key) {
        return stringRedisTemplate.opsForSet().size(key);
    }

    @Override
    public void lock(String lockKey, String value) {
        long begin = System.currentTimeMillis();

        while (System.currentTimeMillis() - begin < LOCK_WAIT_THRESHOLD) {
            boolean acquire = this.lock(lockKey, value, 3000L);
            if (acquire) {
                return;
            }

            try {
                Thread.sleep(500L);
            } catch (InterruptedException var7) {
                Thread.currentThread().interrupt();
            }
        }

        throw new NullPointerException("failed to acquire locks");
    }

    @Override
    public boolean lock(String lockKey, String requestId, Long milliseconds) {
        String script = "return redis.call('set',KEYS[1],ARGV[1],'NX','PX',ARGV[2])";
        DefaultRedisScript<String> defaultRedisScript = new DefaultRedisScript<>();
        defaultRedisScript.setScriptText(script);
        defaultRedisScript.setResultType(String.class);
        // Set parameters, KEYS and ARGV
        List<String> keys = Collections.singletonList(lockKey);
        String execute = stringRedisTemplate.execute(defaultRedisScript, keys, requestId, String.valueOf(milliseconds));
        return LOCK_SUCCESS.equals(execute);
    }

    @Override
    public boolean unlock(String lockKey, String requestId) {
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        DefaultRedisScript<Long> defaultRedisScript = new DefaultRedisScript<>();
        defaultRedisScript.setScriptText(script);
        defaultRedisScript.setResultType(Long.class);
        // Set parameters, KEYS and ARGV
        List<String> keys = Collections.singletonList(lockKey);
        Long execute = stringRedisTemplate.execute(defaultRedisScript, keys, requestId);
        return RELEASE_SUCCESS.equals(execute);
    }

    @Override
    public void delBigSet(String bigSetKey, int deleteCount) {
        if (bigSetKey == null || bigSetKey.isEmpty()) {
            return;
        }
        try {
            ScanOptions scanOptions = ScanOptions.scanOptions().match(bigSetKey).count(deleteCount).build();
            byte[] keyBytes = bigSetKey.getBytes(StandardCharsets.UTF_8);
            redisTemplate.execute((RedisCallback<Void>) connection -> {
                try (Cursor<byte[]> cursor = connection.scan(scanOptions)) {
                    while (cursor.hasNext()) {
                        byte[] memberList = cursor.next();
                        if (memberList != null && memberList.length > 0) {
                            connection.sRem(keyBytes, memberList);
                            sleep(bigSetKey, null);
                        }
                    }
                } catch (Exception e) {
                    log.error("Error scanning and removing members from set {}", bigSetKey, e);
                }
                // delete big key
                connection.del(keyBytes);
                return null;
            });
        } catch (Exception e) {
            log.error(e.getMessage() + "\nError deleting big set", e);
        }
    }

    @Override
    public void delBigHash(String key, int scanCount) {
        try (Cursor<Map.Entry<Object, Object>> cursor = redisTemplate.opsForHash().scan(
                key, ScanOptions.scanOptions().count(scanCount).build())) {
            while (cursor.hasNext()) {
                Map.Entry<Object, Object> entry = cursor.next();
                redisTemplate.opsForHash().delete(key, entry.getKey());
                sleep(key, null);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private void sleep(String key, String[] members) {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error(e.getMessage(), e);
        }
    }

    
    
    /**
     * Rate limiting implementation
     */
    @Override
    public boolean tryAcquire(String rateLimiterKey, Integer rateLimit, Integer rateTime, RateTimeUnitEnum rateTimeUnit) {
        // Get rate limiter instance
        RRateLimiter rateLimiter = redissonRW.getRateLimiter(rateLimiterKey);

        // Initialize rate limiter
        if (!rateLimiter.isExists()) {
            // Convert the passed enum value to Redisson time unit
            RateIntervalUnit redissonTimeUnit;
            switch (rateTimeUnit) {
                case MINUTES:
                    redissonTimeUnit = RateIntervalUnit.MINUTES;
                    break;
                case HOURS:
                    redissonTimeUnit = RateIntervalUnit.HOURS;
                    break;
                case DAYS:
                    redissonTimeUnit = RateIntervalUnit.DAYS;
                    break;
                case SECONDS:
                    redissonTimeUnit = RateIntervalUnit.SECONDS;
                    break;
                case MILLISECONDS:
                    redissonTimeUnit = RateIntervalUnit.MILLISECONDS;
                    break;
                default:
                    redissonTimeUnit = RateIntervalUnit.SECONDS;
                    break;
            }
            rateLimiter.trySetRate(RateType.OVERALL, rateLimit, rateTime, redissonTimeUnit);
        }

        // Try to acquire token
        return rateLimiter.tryAcquire();
    }
    
    private Long convertToSeconds(Integer time, RateTimeUnitEnum unit) {
        switch (unit) {
            case MILLISECONDS:
                return time / 1000L;
            case SECONDS:
                return time.longValue();
            case MINUTES:
                return time * 60L;
            case HOURS:
                return time * 3600L;
            case DAYS:
                return time * 86400L;
            default:
                return time.longValue();
        }
    }

}
