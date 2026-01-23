package com.bank.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Cache configuration for the banking message API.
 * 
 * This configuration sets up Redis-based caching with different TTL
 * settings for various cache regions to improve application performance.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${app.message.cache-ttl:300}")
    private int defaultCacheTtl;

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(defaultCacheTtl))
                .serializeKeysWith(org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        // Configure different TTL for different cache regions
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Individual messages cache - longer TTL since messages don't change often
        cacheConfigurations.put("messages", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Message lists cache - shorter TTL since lists change more frequently
        cacheConfigurations.put("messageList", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        // User-specific message lists - medium TTL
        cacheConfigurations.put("userMessages", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        // Correlated messages cache - longer TTL since correlation relationships are stable
        cacheConfigurations.put("correlatedMessages", defaultConfig.entryTtl(Duration.ofMinutes(20)));
        
        // Message count cache - shorter TTL since counts change frequently
        cacheConfigurations.put("messageCount", defaultConfig.entryTtl(Duration.ofMinutes(2)));
        
        // Search results cache - short TTL since search results can become stale quickly
        cacheConfigurations.put("messageSearch", defaultConfig.entryTtl(Duration.ofMinutes(3)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        
        // Use String serializer for keys
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // Use JSON serializer for values
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        
        template.afterPropertiesSet();
        return template;
    }
}