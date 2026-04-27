package com.demo.ai.aiassistant.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RateLimiterService {

    private final StringRedisTemplate redisTemplate;
    private static final String LIMIT_PREFIX = "qa:ratelimit:";
    // 每分钟最大请求数
    private static final int MAX_REQUESTS_PER_MINUTE = 30;

    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 基于 Redis 计数器的限流
     * @param key 限流标识（如用户IP或全局"global"）
     * @return true=允许，false=限流
     */
    public boolean tryAcquire(String key) {
        String redisKey = LIMIT_PREFIX + key;
        Long count = redisTemplate.opsForValue().increment(redisKey);
        if (count == null) return false;

        // 第一次设置过期时间
        if (count == 1) {
            redisTemplate.expire(redisKey, 1, TimeUnit.MINUTES);
        }
        return count <= MAX_REQUESTS_PER_MINUTE;
    }
}