package com.urlshortener.service;

import com.urlshortener.entity.UrlDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Service for Redis cache operations.
 * Provides caching layer for URL lookups to reduce database load.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String URL_CACHE_PREFIX = "url:";

    @Value("${cache.url.ttl-minutes:60}")
    private int cacheTtlMinutes;

    /**
     * Cache a URL mapping.
     *
     * @param shortCode   the short code
     * @param urlDocument the URL document to cache
     */
    public void cacheUrl(String shortCode, UrlDocument urlDocument) {
        try {
            String key = URL_CACHE_PREFIX + shortCode;

            // Calculate TTL based on expiry time
            Duration ttl = Duration.between(Instant.now(), urlDocument.getExpiry());

            // Don't cache if already expired or TTL is very short
            if (ttl.isNegative() || ttl.toSeconds() < 10) {
                return;
            }

            // Use the shorter of: document expiry or configured cache TTL
            long cacheTtlSeconds = Math.min(ttl.toSeconds(), cacheTtlMinutes * 60L);

            // Store just the long URL for fast redirect lookups
            stringRedisTemplate.opsForValue().set(
                    key,
                    urlDocument.getLongUrl(),
                    cacheTtlSeconds,
                    TimeUnit.SECONDS);

            log.debug("Cached URL {} with TTL {} seconds", shortCode, cacheTtlSeconds);
        } catch (Exception e) {
            // Cache failures should not break the application
            log.warn("Failed to cache URL {}: {}", shortCode, e.getMessage());
        }
    }

    /**
     * Get cached long URL.
     *
     * @param shortCode the short code
     * @return the cached long URL if present
     */
    public Optional<String> getCachedUrl(String shortCode) {
        try {
            String key = URL_CACHE_PREFIX + shortCode;
            String longUrl = stringRedisTemplate.opsForValue().get(key);

            if (longUrl != null) {
                log.debug("Cache hit for {}", shortCode);
                return Optional.of(longUrl);
            }

            log.debug("Cache miss for {}", shortCode);
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to get cached URL {}: {}", shortCode, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Remove URL from cache.
     *
     * @param shortCode the short code
     */
    public void evictUrl(String shortCode) {
        try {
            String key = URL_CACHE_PREFIX + shortCode;
            stringRedisTemplate.delete(key);
            log.debug("Evicted cache for {}", shortCode);
        } catch (Exception e) {
            log.warn("Failed to evict cache for {}: {}", shortCode, e.getMessage());
        }
    }

    /**
     * Update cache TTL (for expiry updates).
     *
     * @param shortCode the short code
     * @param newExpiry the new expiry time
     */
    public void updateCacheTtl(String shortCode, Instant newExpiry) {
        try {
            String key = URL_CACHE_PREFIX + shortCode;

            Duration ttl = Duration.between(Instant.now(), newExpiry);
            if (ttl.isNegative()) {
                evictUrl(shortCode);
                return;
            }

            // Only update if key exists
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
                long cacheTtlSeconds = Math.min(ttl.toSeconds(), cacheTtlMinutes * 60L);
                stringRedisTemplate.expire(key, cacheTtlSeconds, TimeUnit.SECONDS);
                log.debug("Updated cache TTL for {} to {} seconds", shortCode, cacheTtlSeconds);
            }
        } catch (Exception e) {
            log.warn("Failed to update cache TTL for {}: {}", shortCode, e.getMessage());
        }
    }

    /**
     * Check if Redis is available.
     */
    public boolean isAvailable() {
        try {
            stringRedisTemplate.getConnectionFactory().getConnection().ping();
            return true;
        } catch (Exception e) {
            log.warn("Redis is not available: {}", e.getMessage());
            return false;
        }
    }
}
