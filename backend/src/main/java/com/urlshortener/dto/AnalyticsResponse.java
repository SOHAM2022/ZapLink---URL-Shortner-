package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response DTO for URL analytics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    /**
     * The short code.
     */
    private String shortCode;

    /**
     * The original long URL.
     */
    private String longUrl;

    /**
     * When the URL was created.
     */
    private Instant createdAt;

    /**
     * When the URL will expire.
     */
    private Instant expiry;

    /**
     * Total number of redirects/clicks.
     */
    private Long clickCount;

    /**
     * Last time the URL was accessed.
     */
    private Instant lastAccessed;

    /**
     * Total active duration in seconds.
     */
    private Long activeDurationSeconds;

    /**
     * Whether user provided a custom alias.
     */
    private Boolean isCustomAlias;

    /**
     * Whether the URL is still active (not expired).
     */
    private Boolean isActive;
}
