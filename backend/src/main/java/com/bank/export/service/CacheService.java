package com.bank.export.service;

import com.bank.export.entity.DataSizeInfo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing Redis-based caching of export template data size information.
 * Handles caching, retrieval, and invalidation of size calculation results.
 */
@Service
public class CacheService {
    
    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);
    private static final String SIZE_INFO_PREFIX = "export:size:";
    private static final String TEMPLATE_PREFIX = "export:template:";
    private static final String CALCULATION_LOCK_PREFIX = "export:lock:";
    
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${app.cache.size-calculation-ttl:3600}")
    private long defaultTtlSeconds;
    
    @Value("${app.cache.template-info-ttl:1800}")
    private long templateTtlSeconds;
    
    @Autowired
    public CacheService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * Cache data size information
     */
    public void cacheSizeInfo(String templateId, DataSizeInfo sizeInfo, long ttlSeconds) {
        String key = SIZE_INFO_PREFIX + templateId;
        
        try {
            String jsonValue = objectMapper.writeValueAsString(sizeInfo);
            redisTemplate.opsForValue().set(key, jsonValue, Duration.ofSeconds(ttlSeconds));
            
            logger.debug("Cached size info for template {} with TTL {} seconds", templateId, ttlSeconds);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize size info for caching: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Cache data size information with default TTL
     */
    public void cacheSizeInfo(String templateId, DataSizeInfo sizeInfo) {
        cacheSizeInfo(templateId, sizeInfo, defaultTtlSeconds);
    }
    
    /**
     * Get cached data size information
     */
    public DataSizeInfo getCachedSizeInfo(String templateId) {
        String key = SIZE_INFO_PREFIX + templateId;
        
        try {
            String jsonValue = redisTemplate.opsForValue().get(key);
            if (jsonValue != null) {
                DataSizeInfo sizeInfo = objectMapper.readValue(jsonValue, DataSizeInfo.class);
                logger.debug("Retrieved cached size info for template {}", templateId);
                return sizeInfo;
            }
        } catch (JsonProcessingException e) {
            logger.error("Failed to deserialize cached size info: {}", e.getMessage(), e);
            // Remove corrupted cache entry
            redisTemplate.delete(key);
        }
        
        return null;
    }
    
    /**
     * Cache template information
     */
    public void cacheTemplate(String templateId, Object template) {
        String key = TEMPLATE_PREFIX + templateId;
        
        try {
            String jsonValue = objectMapper.writeValueAsString(template);
            redisTemplate.opsForValue().set(key, jsonValue, Duration.ofSeconds(templateTtlSeconds));
            
            logger.debug("Cached template info for ID {}", templateId);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize template for caching: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Get cached template information
     */
    public <T> T getCachedTemplate(String templateId, Class<T> clazz) {
        String key = TEMPLATE_PREFIX + templateId;
        
        try {
            String jsonValue = redisTemplate.opsForValue().get(key);
            if (jsonValue != null) {
                T template = objectMapper.readValue(jsonValue, clazz);
                logger.debug("Retrieved cached template for ID {}", templateId);
                return template;
            }
        } catch (JsonProcessingException e) {
            logger.error("Failed to deserialize cached template: {}", e.getMessage(), e);
            redisTemplate.delete(key);
        }
        
        return null;
    }
    
    /**
     * Evict size information from cache
     */
    public void evictSizeInfo(String templateId) {
        String key = SIZE_INFO_PREFIX + templateId;
        Boolean deleted = redisTemplate.delete(key);
        
        if (Boolean.TRUE.equals(deleted)) {
            logger.debug("Evicted size info cache for template {}", templateId);
        }
    }
    
    /**
     * Evict template from cache
     */
    public void evictTemplate(String templateId) {
        String key = TEMPLATE_PREFIX + templateId;
        Boolean deleted = redisTemplate.delete(key);
        
        if (Boolean.TRUE.equals(deleted)) {
            logger.debug("Evicted template cache for ID {}", templateId);
        }
    }
    
    /**
     * Evict all cache entries for a template
     */
    public void evictAllForTemplate(String templateId) {
        evictSizeInfo(templateId);
        evictTemplate(templateId);
        
        // Also evict any calculation locks
        String lockKey = CALCULATION_LOCK_PREFIX + templateId;
        redisTemplate.delete(lockKey);
        
        logger.info("Evicted all cache entries for template {}", templateId);
    }
    
    /**
     * Check if size calculation is in progress (distributed lock)
     */
    public boolean isCalculationInProgress(String templateId) {
        String lockKey = CALCULATION_LOCK_PREFIX + templateId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey));
    }
    
    /**
     * Acquire calculation lock
     */
    public boolean acquireCalculationLock(String templateId, long timeoutSeconds) {
        String lockKey = CALCULATION_LOCK_PREFIX + templateId;
        String lockValue = String.valueOf(System.currentTimeMillis());
        
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, Duration.ofSeconds(timeoutSeconds));
        
        if (Boolean.TRUE.equals(acquired)) {
            logger.debug("Acquired calculation lock for template {}", templateId);
            return true;
        }
        
        logger.debug("Failed to acquire calculation lock for template {} - already locked", templateId);
        return false;
    }
    
    /**
     * Release calculation lock
     */
    public void releaseCalculationLock(String templateId) {
        String lockKey = CALCULATION_LOCK_PREFIX + templateId;
        Boolean deleted = redisTemplate.delete(lockKey);
        
        if (Boolean.TRUE.equals(deleted)) {
            logger.debug("Released calculation lock for template {}", templateId);
        }
    }
    
    /**
     * Get cache statistics
     */
    public CacheStatistics getCacheStatistics() {
        try {
            Set<String> sizeKeys = redisTemplate.keys(SIZE_INFO_PREFIX + "*");
            Set<String> templateKeys = redisTemplate.keys(TEMPLATE_PREFIX + "*");
            Set<String> lockKeys = redisTemplate.keys(CALCULATION_LOCK_PREFIX + "*");
            
            int sizeInfoCount = sizeKeys != null ? sizeKeys.size() : 0;
            int templateCount = templateKeys != null ? templateKeys.size() : 0;
            int activeLocks = lockKeys != null ? lockKeys.size() : 0;
            
            return new CacheStatistics(sizeInfoCount, templateCount, activeLocks);
        } catch (Exception e) {
            logger.error("Failed to get cache statistics: {}", e.getMessage(), e);
            return new CacheStatistics(0, 0, 0);
        }
    }
    
    /**
     * Clear all cache entries
     */
    public void clearAllCache() {
        try {
            Set<String> allKeys = redisTemplate.keys("export:*");
            if (allKeys != null && !allKeys.isEmpty()) {
                redisTemplate.delete(allKeys);
                logger.info("Cleared {} cache entries", allKeys.size());
            }
        } catch (Exception e) {
            logger.error("Failed to clear cache: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Clear expired cache entries
     */
    public void clearExpiredEntries() {
        // Redis automatically handles TTL expiration, but we can clean up any orphaned entries
        try {
            Set<String> allKeys = redisTemplate.keys("export:*");
            if (allKeys != null) {
                int removedCount = 0;
                for (String key : allKeys) {
                    Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
                    if (ttl != null && ttl == -1) {
                        // Key exists but has no TTL - might be orphaned
                        logger.debug("Found key without TTL: {}", key);
                    }
                }
                
                if (removedCount > 0) {
                    logger.info("Cleaned up {} orphaned cache entries", removedCount);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to clean up expired cache entries: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Update cache TTL for a key
     */
    public boolean updateCacheTtl(String templateId, long newTtlSeconds) {
        String key = SIZE_INFO_PREFIX + templateId;
        
        try {
            Boolean result = redisTemplate.expire(key, Duration.ofSeconds(newTtlSeconds));
            if (Boolean.TRUE.equals(result)) {
                logger.debug("Updated cache TTL for template {} to {} seconds", templateId, newTtlSeconds);
                return true;
            }
        } catch (Exception e) {
            logger.error("Failed to update cache TTL for template {}: {}", templateId, e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * Get remaining TTL for cached entry
     */
    public long getRemainingTtl(String templateId) {
        String key = SIZE_INFO_PREFIX + templateId;
        
        try {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return ttl != null ? ttl : -1;
        } catch (Exception e) {
            logger.error("Failed to get TTL for template {}: {}", templateId, e.getMessage(), e);
            return -1;
        }
    }
    
    /**
     * Check if template has cached size info
     */
    public boolean hasCachedSizeInfo(String templateId) {
        String key = SIZE_INFO_PREFIX + templateId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * Increment cache hit counter
     */
    public void incrementCacheHit(String templateId) {
        String counterKey = "export:stats:hits:" + templateId;
        redisTemplate.opsForValue().increment(counterKey);
        redisTemplate.expire(counterKey, Duration.ofDays(1)); // Keep stats for 1 day
    }
    
    /**
     * Increment cache miss counter
     */
    public void incrementCacheMiss(String templateId) {
        String counterKey = "export:stats:misses:" + templateId;
        redisTemplate.opsForValue().increment(counterKey);
        redisTemplate.expire(counterKey, Duration.ofDays(1)); // Keep stats for 1 day
    }
    
    /**
     * Get cache hit/miss statistics
     */
    public CacheHitStatistics getCacheHitStatistics(String templateId) {
        String hitKey = "export:stats:hits:" + templateId;
        String missKey = "export:stats:misses:" + templateId;
        
        try {
            String hitValue = redisTemplate.opsForValue().get(hitKey);
            String missValue = redisTemplate.opsForValue().get(missKey);
            
            long hits = hitValue != null ? Long.parseLong(hitValue) : 0;
            long misses = missValue != null ? Long.parseLong(missValue) : 0;
            
            return new CacheHitStatistics(hits, misses);
        } catch (Exception e) {
            logger.error("Failed to get cache hit statistics for template {}: {}", templateId, e.getMessage(), e);
            return new CacheHitStatistics(0, 0);
        }
    }
    
    /**
     * Inner class for cache statistics
     */
    public static class CacheStatistics {
        private final int sizeInfoCount;
        private final int templateCount;
        private final int activeLocks;
        
        public CacheStatistics(int sizeInfoCount, int templateCount, int activeLocks) {
            this.sizeInfoCount = sizeInfoCount;
            this.templateCount = templateCount;
            this.activeLocks = activeLocks;
        }
        
        public int getSizeInfoCount() { return sizeInfoCount; }
        public int getTemplateCount() { return templateCount; }
        public int getActiveLocks() { return activeLocks; }
        public int getTotalEntries() { return sizeInfoCount + templateCount; }
    }
    
    /**
     * Inner class for cache hit statistics
     */
    public static class CacheHitStatistics {
        private final long hits;
        private final long misses;
        
        public CacheHitStatistics(long hits, long misses) {
            this.hits = hits;
            this.misses = misses;
        }
        
        public long getHits() { return hits; }
        public long getMisses() { return misses; }
        public long getTotal() { return hits + misses; }
        public double getHitRatio() {
            long total = getTotal();
            return total > 0 ? (double) hits / total : 0.0;
        }
    }
}