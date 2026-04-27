package com.demo.ai.aiassistant.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HealthCheckRunner implements CommandLineRunner {

    private final StringRedisTemplate redisTemplate;

    public HealthCheckRunner(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            redisTemplate.opsForValue().get("health:check");
            log.info("✅ Redis 连接正常");
        } catch (Exception e) {
            log.error("❌ Redis 连接失败: {}", e.getMessage());
        }
    }
}