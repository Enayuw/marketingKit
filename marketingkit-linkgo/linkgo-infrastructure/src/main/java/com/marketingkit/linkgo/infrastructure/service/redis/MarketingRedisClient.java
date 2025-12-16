package com.marketingkit.linkgo.infrastructure.service.redis;



import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.domain.service.redis.model.valobj.RateTimeUnitEnum;

import io.etcd.jetcd.shaded.javax.annotation.PostConstruct;
import io.lettuce.core.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import tech.dyna.redis.RedisClients;
import tech.dyna.redis.client.ProxyRedisClient;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Redis client
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "international.type", havingValue = "inner")
public class MarketingRedisClient implements RedisClient {

    private static final String LOCK_SUCCESS = "OK";
    private static final Long RELEASE_SUCCESS = 1L;
    private static final Long LOCK_WAIT_THRESHOLD = 30000L;

    @Resource
    RedissonClient redissonRW;

    @PostConstruct
    public void init() {
        log.info("MarketingRedisClient init");
    }


    @Override
    public void set(String key, String value) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            marketingRedisClient.set(key, value);
        } catch (Exception e) {
            log.warn("set error", e);
            try {
                ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
                marketingRedisClient.set(key, value);
            } catch (Exception e1) {
                log.error("set error", e1);
            }
        }
    }

    /**
     * Write value and set expiration time
     *
     * @param key
     * @param value
     * @param seconds Seconds
     */
    @Override
    public void setex(String key, String value, int seconds) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            marketingRedisClient.setex(key, seconds, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Write only if key does not exist
     * Expiration time and write operation are not atomic
     *
     * @param key     redisKey
     * @param value   redis value
     * @param seconds Expiration time in seconds
     * @return
     */
    @Override
    public Boolean setnx(String key, String value, int seconds) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            Boolean setnx = marketingRedisClient.setnx(key, value);
            if (setnx) {
                marketingRedisClient.expire(key, seconds);
            }
            return setnx;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String get(String key) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            String str = marketingRedisClient.get(key);
            return str;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public String get(String key, String typeNo) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            String str = marketingRedisClient.get(getUnionKey(key, typeNo));
            return str;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Delete key
    @Override
    public long del(String key) {
        try {
            ProxyRedisClient<String, Object> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            long size = marketingRedisClient.del(key);
            return size;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * INCR command is used to increment the integer value of a key. If the key does not exist, returns 1
     *
     * @param key
     * @return
     */
    @Override
    public Long incr(String key) {
        try {
            ProxyRedisClient<String, Object> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            Long count = marketingRedisClient.incr(key);
            return count;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Increase by the provided amount
     *
     * @param key
     * @param number
     * @return
     */
    @Override
    public Long incrBy(String key, long number) {
        try {
            ProxyRedisClient<String, Object> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            try {
                Long count = marketingRedisClient.incrby(key, number);
                return count;
            } catch (Exception e) {
                log.warn("incrBy error", e);
                try {
                    Long count = marketingRedisClient.incrby(key, number);
                    return count;
                } catch (Exception e1) {
                    log.error("incrBy error", e1);
                    return null;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Add expiration time to key
     *
     * @param key
     * @param seconds Unit: seconds
     * @return
     */
    @Override
    public Boolean expire(String key, int seconds) {
        ProxyRedisClient<String, Object> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.expire(key, seconds);
    }

    /**
     * Get all keys of the hash
     *
     * @param hkey
     * @return
     */
    @Override
    public List<String> hkeys(String hkey) {
        ProxyRedisClient<String, Object> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.hkeys(hkey);
    }

    /**
     * Get the value of a key in the hash
     *
     * @param hkey
     * @param key
     * @return
     */
    @Override
    public String hget(String hkey, String key) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String result = marketingRedisClient.hget(hkey, key);
        return result;
    }


    /**
     * Assign a key and value to the hash
     *
     * @param hkey
     * @param key
     * @param value
     * @return
     */
    @Override
    public Boolean hset(String hkey, String key, String value) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.hset(hkey, key, value);
    }

    @Override
    public String hset(String hkey, HashMap<String, String> map) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.hmset(hkey, map);
    }

    /**
     * Delete a key from the hash
     *
     * @param hkey
     * @param key
     * @return
     */
    @Override
    public Long hdel(String hkey, String key) {
        ProxyRedisClient<String, Object> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Long result = marketingRedisClient.hdel(hkey, key);
        return result;
    }

    /**
     * Check if the data key exists
     *
     * @param key
     * @return
     */
    @Override
    public Boolean exists(String key) {
        ProxyRedisClient<String, Object> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Long flag = marketingRedisClient.exists(key);
        return !Long.valueOf(0L).equals(flag);
    }

    /**
     * Add a list to set
     *
     * @param key
     * @param value
     * @return The number of added successful
     */
    @Override
    public Long sadd(String key, List<String> value) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String[] values = new String[]{};
        String[] vals = value.toArray(values);
        Long result = marketingRedisClient.sadd(key, vals);
        return result;
    }

    /**
     * Add an array to set
     *
     * @param key
     * @param member
     * @return The number of added successful
     */
    @Override
    public Long saddMember(String key, String... member) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Long result = marketingRedisClient.sadd(key, member);
        return result;
    }

    /**
     * Check if the set contains the object
     *
     * @param key
     * @param member
     * @return
     */
    @Override
    public Boolean sismember(String key, String member) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Boolean result = marketingRedisClient.sismember(key, member);
        return result;
    }


    /**
     * Return all members of the set
     *
     * @param key
     * @return
     */
    @Override
    public Set<String> smembers(String key) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Set<String> smembers = marketingRedisClient.smembers(key);
        return smembers;
    }

    /**
     * 2022/11/17 15:53
     * Remove a random element from the collection or multiple random elements
     */
    @Override
    public Set<String> spop(String key, int count) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.spop(key, count);
    }

    /**
     * 2022/9/1 17:55
     * Get the number of elements in the set
     */
    @Override
    public Long scard(String key) {
        ProxyRedisClient<String, Object> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return marketingRedisClient.scard(key);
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
                var7.printStackTrace();
            }
        }

        throw new NullPointerException("Failed to acquire lock");
    }

    @Override
    public boolean lock(String lockKey, String requestId, Long milliseconds) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String script = "return redis.call('set',KEYS[1],ARGV[1],'NX','PX',ARGV[2])";
        String[] keys = new String[1];
        keys[0] = lockKey;
        String result = marketingRedisClient.eval(script, ScriptOutputType.STATUS, keys, requestId, milliseconds.toString());
        return LOCK_SUCCESS.equals(result);
    }

    @Override
    public boolean unlock(String lockKey, String requestId) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        String[] keys = new String[1];
        keys[0] = lockKey;
        Long result = marketingRedisClient.eval(script, ScriptOutputType.INTEGER, keys, requestId);
        return RELEASE_SUCCESS.equals(result);
    }

    @Override
    public void delBigSet(String bigSetKey, int deleteCount) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String cursorIndex = "0";
        ScanCursor cursor = ScanCursor.of(cursorIndex);
        do {
            ValueScanCursor<String> sscan = marketingRedisClient.sscan(bigSetKey, cursor, ScanArgs.Builder.limit(deleteCount));
            List<String> memberList = sscan.getValues();
            if (CollectionUtils.isNotEmpty(memberList)) {
                String[] members = memberList.stream().map(Object::toString).toArray(String[]::new);
                marketingRedisClient.srem(bigSetKey, members);
                sleep();
            }
            cursorIndex = sscan.getCursor();
            cursor.setCursor(cursorIndex);
        } while (!"0".equals(cursorIndex));
        // Delete bigkey
        marketingRedisClient.del(bigSetKey);
    }

    @Override
    public void delBigHash(String bigSetKey, int deleteCount) {
        ProxyRedisClient<String, String> marketingRedisClient = null;
        try {
            marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String cursorIndex = "0";
        ScanCursor cursor = ScanCursor.of(cursorIndex);
        do {
            MapScanCursor<String, String> hscan = marketingRedisClient.hscan(bigSetKey, cursor, ScanArgs.Builder.limit(deleteCount));
            Map<String, String> map = hscan.getMap();
            if (map != null) {
                String[] keys = map.keySet().stream().toArray(String[]::new);
                if (keys.length > 0) {
                    marketingRedisClient.hdel(bigSetKey, keys);
                    sleep();
                }
            }
            cursorIndex = hscan.getCursor();
            cursor.setCursor(cursorIndex);
        } while (!"0".equals(cursorIndex));
        // Delete bigkey
        marketingRedisClient.del(bigSetKey);
    }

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

    @Override
    public Boolean expire(String key, String typeNo, int seconds) {
        try {
            ProxyRedisClient<String, String> marketingRedisClient = RedisClients.getRedisClient("marketing_redis");
            Boolean result = marketingRedisClient.expire(getUnionKey(key, typeNo), seconds);
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private void sleep() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            log.error(e.getMessage(), e);
        }
    }

    // Set composite primary key
    public String getUnionKey(String key, String typeNo) {
        StringBuilder strBud = new StringBuilder();
        if (typeNo != null && !"".equals(typeNo.trim())) {
            strBud.append(typeNo).append("_");
        }
        strBud.append(key);
        return strBud.toString();
    }
}
