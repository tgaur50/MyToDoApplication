package com.spring.projects.MyToDoListApp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisConnectionTest {

    /*@Bean
    public CommandLineRunner testRedis(StringRedisTemplate redisTemplate) {
        return args -> {
            try {
                // Write a test key
                redisTemplate.opsForValue().set("test:connection", "OK");

                // Read it back
                String value = redisTemplate.opsForValue().get("test:connection");
                System.out.println("✅ Redis connected successfully! Value = " + value);
            } catch (Exception e) {
                System.err.println("❌ Redis connection failed: " + e.getMessage());
            }
        };
    }*/
}
