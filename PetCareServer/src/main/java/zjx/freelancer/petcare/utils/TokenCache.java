package zjx.freelancer.petcare.utils;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * Token缓存工具类
 * 用于缓存萤石云访问令牌，支持过期时间管理
 */
@Slf4j
public class TokenCache {
    
    private static final Cache<String, CachedToken> tokenCache = CacheBuilder.newBuilder()
            .maximumSize(10000)
            .expireAfterWrite(7, TimeUnit.DAYS) // 最大缓存7天，实际过期时间由token的expireTime决定
            .build();
    
    /**
     * 缓存的Token信息
     */
    @Getter
    public static class CachedToken {
        private final String token;
        private final long expireTimestamp; // 过期时间戳（毫秒）
        
        public CachedToken(String token, long expireTimestamp) {
            this.token = token;
            this.expireTimestamp = expireTimestamp;
        }

        /**
         * 检查token是否已过期
         */
        public boolean isExpired() {
            return System.currentTimeMillis() >= expireTimestamp;
        }
        
        /**
         * 获取剩余有效时间（毫秒）
         */
        public long getRemainingTime() {
            return Math.max(0, expireTimestamp - System.currentTimeMillis());
        }
    }
    
    /**
     * 从缓存获取token
     * @param key 缓存key
     * @return 缓存的token，如果不存在或已过期则返回null
     */
    public static CachedToken get(String key) {
        CachedToken cached = tokenCache.getIfPresent(key);
        if (cached != null && cached.isExpired()) {
            // token已过期，从缓存中移除
            tokenCache.invalidate(key);
            log.debug("Token expired and removed from cache: {}", key);
            return null;
        }
        return cached;
    }
    
    /**
     * 将token存入缓存
     * @param key 缓存key
     * @param token token值
     * @param expireTime 过期时间字符串（格式：yyyy-MM-dd HH:mm:ss 或 时间戳）
     */
    public static void put(String key, String token, String expireTime) {
        long expireTimestamp = parseExpireTime(expireTime);
        CachedToken cachedToken = new CachedToken(token, expireTimestamp);
        tokenCache.put(key, cachedToken);
        log.debug("Token cached: key={}, expireTime={}", key, expireTime);
    }
    
    /**
     * 将token存入缓存（使用时间戳）
     * @param key 缓存key
     * @param token token值
     * @param expireTimestamp 过期时间戳（毫秒）
     */
    public static void put(String key, String token, long expireTimestamp) {
        CachedToken cachedToken = new CachedToken(token, expireTimestamp);
        tokenCache.put(key, cachedToken);
        log.debug("Token cached: key={}, expireTimestamp={}", key, expireTimestamp);
    }
    
    /**
     * 清除指定key的缓存
     */
    public static void invalidate(String key) {
        tokenCache.invalidate(key);
        log.debug("Token cache invalidated: {}", key);
    }
    
    /**
     * 清除所有缓存
     */
    public static void clear() {
        tokenCache.invalidateAll();
        log.debug("All token cache cleared");
    }
    
    /**
     * 解析过期时间字符串
     * 支持格式：
     * 1. yyyy-MM-dd HH:mm:ss
     * 2. 时间戳（毫秒或秒）
     */
    private static long parseExpireTime(String expireTime) {
        if (expireTime == null || expireTime.isEmpty()) {
            // 如果没有提供过期时间，默认1小时后过期
            return System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1);
        }
        
        try {
            // 尝试解析为时间戳（毫秒）
            if (expireTime.matches("\\d+")) {
                long timestamp = Long.parseLong(expireTime);
                // 如果时间戳小于当前时间，可能是秒级时间戳，转换为毫秒
                if (timestamp < System.currentTimeMillis() / 1000) {
                    timestamp = timestamp * 1000;
                }
                return timestamp;
            }
            
            // 尝试解析为日期时间格式 yyyy-MM-dd HH:mm:ss
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime dateTime = LocalDateTime.parse(expireTime, formatter);
            return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            
        } catch (Exception e) {
            log.warn("Failed to parse expireTime: {}, using default 1 hour expiration", expireTime, e);
            // 解析失败，默认1小时后过期
            return System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1);
        }
    }
}

