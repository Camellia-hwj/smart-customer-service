package com.demo.ai.aiassistant.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CacheService {

    private final StringRedisTemplate redisTemplate;

    // 缓存键前缀
    private static final String CACHE_PREFIX = "qa:cache:";
    // 缓存过期时间（分钟）
    private static final long TTL_MINUTES = 30;

    public CacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 从 Redis 获取缓存
     */
    public String get(String question) {
        return redisTemplate.opsForValue().get(CACHE_PREFIX + question);
    }

    /**
     * 存入 Redis，设置过期时间
     */
    public void put(String question, String answer) {
        redisTemplate.opsForValue().set(CACHE_PREFIX + question, answer, TTL_MINUTES, TimeUnit.MINUTES);
    }

    /**
     * 获取缓存数量（仅用于监控，线上慎用 keys）
     */
    public int size() {
        return redisTemplate.keys(CACHE_PREFIX + "*").size();
    }

    /**
     * 清除所有 QA 缓存
     */
    public void clear() {
        redisTemplate.delete(redisTemplate.keys(CACHE_PREFIX + "*"));
    }
}