package com.urlshortener.service;

import com.urlshortener.dto.AnalyticsResponse;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.entity.UrlDocument;
import com.urlshortener.exception.AliasAlreadyExistsException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.util.Base62Encoder;
import com.urlshortener.util.UrlValidatorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Core business logic for URL shortening operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UrlShortenerService {

    private final UrlRepository urlRepository;
    private final RedisService redisService;
    private final Base62Encoder base62Encoder;
    private final UrlValidatorUtil urlValidator;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.default-expiry-minutes:1440}")
    private int defaultExpiryMinutes;

    private static final int MAX_GENERATION_ATTEMPTS = 5;

    /**
     * Create a new shortened URL.
     *
     * @param request the creation request
     * @return the created URL response
     */
    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        // Validate URL
        urlValidator.validateUrl(request.getLongUrl());

        // Validate and determine short code
        String shortCode;
        boolean isCustomAlias = false;

        if (request.getCustomAlias() != null && !request.getCustomAlias().isBlank()) {
            // Validate custom alias
            urlValidator.validateAlias(request.getCustomAlias());

            // Check if alias is available (handles expired aliases)
            checkAliasAvailability(request.getCustomAlias());

            shortCode = request.getCustomAlias();
            isCustomAlias = true;
            log.info("Using custom alias: {}", shortCode);
        } else {
            // Generate unique short code
            shortCode = generateUniqueShortCode();
            log.info("Generated short code: {}", shortCode);
        }

        // Calculate expiry
        int expiryMinutes = request.getExpiryMinutes() != null
                ? request.getExpiryMinutes()
                : defaultExpiryMinutes;

        Instant now = Instant.now();
        Instant expiry = now.plus(Duration.ofMinutes(expiryMinutes));

        // Create document
        UrlDocument document = UrlDocument.builder()
                .id(shortCode)
                .longUrl(request.getLongUrl())
                .createdAt(now)
                .expiry(expiry)
                .clickCount(0L)
                .isCustomAlias(isCustomAlias)
                .build();

        // Save to MongoDB
        urlRepository.save(document);
        log.info("Saved URL document: {}", shortCode);

        // Cache in Redis
        redisService.cacheUrl(shortCode, document);

        // Build response
        return UrlResponse.builder()
                .shortCode(shortCode)
                .shortUrl(baseUrl + "/" + shortCode)
                .longUrl(request.getLongUrl())
                .createdAt(now)
                .expiry(expiry)
                .isCustomAlias(isCustomAlias)
                .build();
    }

    /**
     * Check if an alias is available for use.
     * Handles expired aliases by cleaning them up and allowing reuse.
     *
     * Logic:
     * 1. If alias exists in Redis (cached) → it's active, block it
     * 2. If alias exists in MongoDB:
     * - If expired → delete from MongoDB and Redis, allow reuse
     * - If not expired → block it
     * 3. If not in either → allow reuse
     *
     * @param alias the alias to check
     * @throws AliasAlreadyExistsException if the alias is in use and not expired
     */
    private void checkAliasAvailability(String alias) {
        Instant now = Instant.now();

        // Step 1: Check Redis cache first
        // If it's in Redis, the URL is likely still active
        Optional<String> cachedUrl = redisService.getCachedUrl(alias);
        if (cachedUrl.isPresent()) {
            // Double-check with MongoDB to confirm it's not expired
            Optional<UrlDocument> docOpt = urlRepository.findById(alias);
            if (docOpt.isPresent()) {
                UrlDocument doc = docOpt.get();
                if (doc.getExpiry().isAfter(now)) {
                    // Still active - block reuse
                    log.debug("Alias {} is in Redis and not expired, blocking reuse", alias);
                    throw new AliasAlreadyExistsException(alias);
                } else {
                    // Expired in MongoDB but still in Redis - clean up
                    log.info("Alias {} is expired, cleaning up for reuse", alias);
                    cleanupExpiredAlias(alias);
                    return; // Available for reuse
                }
            } else {
                // In Redis but not in MongoDB (edge case - TTL already deleted it)
                // Clean Redis and allow reuse
                log.info("Alias {} in Redis but not in MongoDB, cleaning Redis", alias);
                redisService.evictUrl(alias);
                return; // Available for reuse
            }
        }

        // Step 2: Not in Redis, check MongoDB directly
        Optional<UrlDocument> docOpt = urlRepository.findById(alias);
        if (docOpt.isPresent()) {
            UrlDocument doc = docOpt.get();
            if (doc.getExpiry().isAfter(now)) {
                // Not expired - block reuse
                log.debug("Alias {} exists in MongoDB and not expired, blocking reuse", alias);
                throw new AliasAlreadyExistsException(alias);
            } else {
                // Expired - clean up and allow reuse
                log.info("Alias {} is expired in MongoDB, cleaning up for reuse", alias);
                cleanupExpiredAlias(alias);
                return; // Available for reuse
            }
        }

        // Step 3: Not in Redis or MongoDB - available for use
        log.debug("Alias {} is available for use", alias);
    }

    /**
     * Clean up an expired alias from both MongoDB and Redis.
     *
     * @param alias the alias to clean up
     */
    private void cleanupExpiredAlias(String alias) {
        try {
            // Delete from MongoDB
            urlRepository.deleteById(alias);
            log.debug("Deleted expired alias {} from MongoDB", alias);
        } catch (Exception e) {
            log.warn("Failed to delete expired alias {} from MongoDB: {}", alias, e.getMessage());
        }

        try {
            // Evict from Redis
            redisService.evictUrl(alias);
            log.debug("Evicted expired alias {} from Redis", alias);
        } catch (Exception e) {
            log.warn("Failed to evict expired alias {} from Redis: {}", alias, e.getMessage());
        }
    }

    /**
     * Resolve short code to long URL for redirect.
     *
     * @param shortCode the short code
     * @return the long URL
     */
    public String resolveUrl(String shortCode) {
        // Try cache first
        Optional<String> cached = redisService.getCachedUrl(shortCode);
        if (cached.isPresent()) {
            // Increment click count asynchronously (fire and forget)
            incrementClickCountAsync(shortCode);
            return cached.get();
        }

        // Cache miss - check database
        Instant now = Instant.now();
        UrlDocument document = urlRepository.findByIdAndNotExpired(shortCode, now)
                .orElseThrow(() -> {
                    // Check if it exists but is expired
                    if (urlRepository.existsById(shortCode)) {
                        return new UrlExpiredException(shortCode);
                    }
                    return new UrlNotFoundException(shortCode);
                });

        // Update click count and last accessed
        urlRepository.incrementClickCount(shortCode, now);

        // Cache for future requests
        redisService.cacheUrl(shortCode, document);

        log.info("Resolved {} to {}", shortCode, document.getLongUrl());
        return document.getLongUrl();
    }

    /**
     * Get analytics for a short URL.
     *
     * @param shortCode the short code
     * @return the analytics response
     */
    public AnalyticsResponse getAnalytics(String shortCode) {
        UrlDocument document = urlRepository.findById(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        Instant now = Instant.now();
        boolean isActive = document.getExpiry().isAfter(now);

        // Calculate active duration
        long activeDurationSeconds;
        if (isActive) {
            activeDurationSeconds = Duration.between(document.getCreatedAt(), now).getSeconds();
        } else {
            activeDurationSeconds = Duration.between(document.getCreatedAt(), document.getExpiry()).getSeconds();
        }

        return AnalyticsResponse.builder()
                .shortCode(shortCode)
                .longUrl(document.getLongUrl())
                .createdAt(document.getCreatedAt())
                .expiry(document.getExpiry())
                .clickCount(document.getClickCount())
                .lastAccessed(document.getLastAccessed())
                .activeDurationSeconds(activeDurationSeconds)
                .isCustomAlias(document.getIsCustomAlias())
                .isActive(isActive)
                .build();
    }

    /**
     * Delete a short URL.
     *
     * @param shortCode the short code
     */
    @Transactional
    public void deleteUrl(String shortCode) {
        if (!urlRepository.existsById(shortCode)) {
            throw new UrlNotFoundException(shortCode);
        }

        urlRepository.deleteById(shortCode);
        redisService.evictUrl(shortCode);

        log.info("Deleted URL: {}", shortCode);
    }

    /**
     * Update expiry for a short URL.
     *
     * @param shortCode        the short code
     * @param newExpiryMinutes new expiry in minutes from now
     * @return the updated URL response
     */
    @Transactional
    public UrlResponse updateExpiry(String shortCode, int newExpiryMinutes) {
        UrlDocument document = urlRepository.findById(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        Instant newExpiry = Instant.now().plus(Duration.ofMinutes(newExpiryMinutes));
        document.setExpiry(newExpiry);

        urlRepository.save(document);
        redisService.updateCacheTtl(shortCode, newExpiry);

        log.info("Updated expiry for {} to {}", shortCode, newExpiry);

        return UrlResponse.builder()
                .shortCode(shortCode)
                .shortUrl(baseUrl + "/" + shortCode)
                .longUrl(document.getLongUrl())
                .createdAt(document.getCreatedAt())
                .expiry(newExpiry)
                .isCustomAlias(document.getIsCustomAlias())
                .build();
    }

    /**
     * Generate a unique short code.
     * Also handles expired codes by cleaning them up.
     */
    private String generateUniqueShortCode() {
        for (int i = 0; i < MAX_GENERATION_ATTEMPTS; i++) {
            String code = base62Encoder.generateShortCode();

            // Check if code is available (handles expired codes too)
            if (isCodeAvailable(code)) {
                return code;
            }

            log.debug("Short code collision, retrying: {}", code);
        }

        // Fallback: use longer code
        String code = base62Encoder.generateShortCode(10);
        log.warn("Using longer short code after {} collisions: {}", MAX_GENERATION_ATTEMPTS, code);
        return code;
    }

    /**
     * Check if a generated code is available.
     * Cleans up expired codes to allow reuse.
     *
     * @param code the code to check
     * @return true if available, false otherwise
     */
    private boolean isCodeAvailable(String code) {
        Optional<UrlDocument> docOpt = urlRepository.findById(code);

        if (docOpt.isEmpty()) {
            return true; // Not in database, available
        }

        UrlDocument doc = docOpt.get();
        Instant now = Instant.now();

        if (doc.getExpiry().isBefore(now)) {
            // Expired - clean up and allow reuse
            cleanupExpiredAlias(code);
            return true;
        }

        return false; // Not expired, not available
    }

    /**
     * Increment click count asynchronously for cached URLs.
     * This is best-effort to not slow down redirects.
     */
    private void incrementClickCountAsync(String shortCode) {
        try {
            urlRepository.incrementClickCount(shortCode, Instant.now());
        } catch (Exception e) {
            log.warn("Failed to increment click count for {}: {}", shortCode, e.getMessage());
        }
    }
}
