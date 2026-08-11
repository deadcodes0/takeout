package com.sky.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
@Slf4j
public class RedisConfiguration {

    private static final Long DEFAULT_DURATION = 1L;

    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory factory) {
        log.info("开始创建redis模板对象...");
        RedisTemplate redisTemplate = new RedisTemplate();
        redisTemplate.setConnectionFactory(factory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        return redisTemplate;
    }

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 1. 配置全局默认配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(DEFAULT_DURATION))
                .disableCachingNullValues();      // 禁止缓存null值

//        // 2. 为特定缓存区域配置各自的TTL
//        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
//        // 为名为 "users" 的缓存区域设置TTL为1小时
//        cacheConfigurations.put("users", RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofHours(1)));
//        // 为名为 "products" 的缓存区域设置TTL为10分钟
//        cacheConfigurations.put("products", RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofMinutes(10)));

        // 3. 构建RedisCacheManager
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)                 // 设置默认配置
                .transactionAware()          // 关键：开启事务感知
//                .withInitialCacheConfigurations(cacheConfigurations) // 设置特定缓存配置
                .build();
    }
}
