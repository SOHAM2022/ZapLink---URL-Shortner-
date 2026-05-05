package com.urlshortener.service;

import com.urlshortener.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * IP-based rate limiting service using Redis sliding window.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimiterService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String RATE_LIMIT_PREFIX = "ratelimit:";
    private static final int WINDOW_SECONDS = 60;

    @Value("${ratelimit.create.max-requests:10}")
    private int createMaxRequests;

    @Value("${ratelimit.redirect.max-requests:100}")
    private int redirectMaxRequests;

    @Value("${ratelimit.enabled:true}")
    private boolean rateLimitEnabled;

    /**
     * Check and increment rate limit for URL creation.
     *
     * @param clientIp the client IP address
     * @throws RateLimitExceededException if rate limit is exceeded
     */
    public void checkCreateRateLimit(String clientIp) {
        checkRateLimit(clientIp, "create", createMaxRequests);
    }

    /**
     * Check and increment rate limit for redirect.
     *
     * @param clientIp the client IP address
     * @throws RateLimitExceededException if rate limit is exceeded
     */
    public void checkRedirectRateLimit(String clientIp) {
        checkRateLimit(clientIp, "redirect", redirectMaxRequests);
    }

    /**
     * Generic rate limit check using sliding window counter.
     *
     * @param clientIp    the client IP
     * @param action      the action type
     * @param maxRequests maximum requests allowed per window
     */
    private void checkRateLimit(String clientIp, String action, int maxRequests) {
        if (!rateLimitEnabled) {
            return;
        }

        try {
            String key = RATE_LIMIT_PREFIX + action + ":" + clientIp;

            // Increment and get current count
            Long count = stringRedisTemplate.opsForValue().increment(key);

            if (count == null) {
                return; // Redis unavailable, allow request
            }

            // Set TTL on first request
            if (count == 1) {
                stringRedisTemplate.expire(key, WINDOW_SECONDS, TimeUnit.SECONDS);
            }

            if (count > maxRequests) {
                // Get remaining TTL for Retry-After header
                Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
                int retryAfter = ttl != null && ttl > 0 ? ttl.intValue() : WINDOW_SECONDS;

                log.warn("Rate limit exceeded for {} on action {}: {} requests",
                        clientIp, action, count);

                throw new RateLimitExceededException(
                        String.format("Rate limit exceeded. Maximum %d requests per minute allowed for %s",
                                maxRequests, action),
                        retryAfter);
            }

            log.debug("Rate limit check passed for {} on {}: {}/{}",
                    clientIp, action, count, maxRequests);

        } catch (RateLimitExceededException e) {
            throw e;
        } catch (Exception e) {
            // Rate limit failures should not break the application
            log.warn("Rate limit check failed, allowing request: {}", e.getMessage());
        }
    }

    /**
     * Get remaining requests for a client.
     *
     * @param clientIp    the client IP
     * @param action      the action type
     * @param maxRequests maximum requests allowed
     * @return remaining requests
     */
    public int getRemainingRequests(String clientIp, String action, int maxRequests) {
        try {
            String key = RATE_LIMIT_PREFIX + action + ":" + clientIp;
            String value = stringRedisTemplate.opsForValue().get(key);

            if (value == null) {
                return maxRequests;
            }

            int used = Integer.parseInt(value);
            return Math.max(0, maxRequests - used);
        } catch (Exception e) {
            return maxRequests;
        }
    }

    /**
     * Reset rate limit for a client (admin function).
     *
     * @param clientIp the client IP
     * @param action   the action type
     */
    public void resetRateLimit(String clientIp, String action) {
        try {
            String key = RATE_LIMIT_PREFIX + action + ":" + clientIp;
            stringRedisTemplate.delete(key);
            log.info("Reset rate limit for {} on {}", clientIp, action);
        } catch (Exception e) {
            log.warn("Failed to reset rate limit: {}", e.getMessage());
        }
    }
}
